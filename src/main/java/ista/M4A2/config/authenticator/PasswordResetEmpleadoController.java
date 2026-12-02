package ista.M4A2.config.authenticator;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ista.M4A2.dto.ApiResponse;
import ista.M4A2.dto.ResetPasswordRequest;
import ista.M4A2.models.entity.PersonaEmpleado;
import ista.M4A2.models.entity.PersonaPaciente;
import ista.M4A2.models.services.serv.PersonaEmpleadoService;
import ista.M4A2.verificaciones.PasswordValidator;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;

@RestController
@RequestMapping("/api/auth/empleado")
public class PasswordResetEmpleadoController {

	private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
	private static final int TOKEN_EXPIRATION_MINUTES = 15;

	@Autowired
	private PersonaEmpleadoService personaEmpleadoService;

	@Autowired
	private ista.M4A2.models.services.serv.IPersonaPacienteService personaPacienteService;

	@Autowired
	private JavaMailSender mailSender;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private ista.M4A2.models.services.impl.EmailService emailService;

	@PostMapping("/forgot-password")
	public ResponseEntity<ApiResponse> forgotPassword(@RequestParam String correo) {
		try {
			// Validar formato de correo
			if (!EMAIL_PATTERN.matcher(correo).matches()) {
				return ResponseEntity.badRequest().body(new ApiResponse(false, "Formato de correo inválido"));
			}

			// VALIDACIÓN DE ROL CRUZADO: Verificar si el correo pertenece a un paciente
			PersonaPaciente paciente = personaPacienteService.findByCorreo(correo);
			if (paciente != null) {
				// El correo pertenece a un paciente, no a un empleado
				return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
						new ApiResponse(false,
								"ROL_MISMATCH: Este correo pertenece a un paciente. Por favor usa el login de paciente."));
			}

			// Buscar empleado por correo
			PersonaEmpleado empleado = null;
			try {
				empleado = personaEmpleadoService.obtenerPorCorreo(correo);
			} catch (RuntimeException e) {
				// Correo no autorizado (no es empleado)
				return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
						new ApiResponse(false,
								"CORREO_NO_AUTORIZADO: Correo no autorizado. Contacta al administrador para obtener acceso."));
			}

			// Validar si es cuenta solo-Google (sin contraseña)
			if (empleado.getAuthProvider() == PersonaEmpleado.AuthProvider.GOOGLE
					&& empleado.getPassword() == null) {
				return ResponseEntity.badRequest().body(
						new ApiResponse(false,
								"GOOGLE_ACCOUNT: Este usuario se registró con Google. Inicie sesión de esa manera."));
			}

			// Generar código de 6 dígitos
			String resetCode = ista.M4A2.verificaciones.CodeGenerator.generateResetCode();
			empleado.setResetCode(resetCode);
			empleado.setResetCodeExpiration(LocalDateTime.now().plusMinutes(TOKEN_EXPIRATION_MINUTES));
			personaEmpleadoService.guardar(empleado);

			// Enviar correo con código
			emailService.sendPasswordResetCode(empleado.getCorreo(), resetCode, TOKEN_EXPIRATION_MINUTES);

			return ResponseEntity.ok()
					.body(new ApiResponse(true, "Código de recuperación enviado a su correo. Válido por "
							+ TOKEN_EXPIRATION_MINUTES + " minutos."));
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse(false, "Error al procesar la solicitud"));
		}
	}

	@PostMapping("/verify-reset-code")
	public ResponseEntity<?> verifyResetCode(@RequestBody ista.M4A2.dto.VerifyCodeRequest request) {
		try {
			// Buscar empleado
			PersonaEmpleado empleado = personaEmpleadoService.obtenerPorCorreo(request.getCorreo());
			if (empleado == null) {
				return ResponseEntity.badRequest()
						.body(new ApiResponse(false, "Correo no encontrado"));
			}

			// Verificar código
			if (empleado.getResetCode() == null || !request.getCodigo().equals(empleado.getResetCode())) {
				return ResponseEntity.badRequest()
						.body(new ApiResponse(false, "Código inválido"));
			}

			// Verificar expiración
			if (empleado.getResetCodeExpiration().isBefore(LocalDateTime.now())) {
				empleado.setResetCode(null);
				empleado.setResetCodeExpiration(null);
				personaEmpleadoService.guardar(empleado);
				return ResponseEntity.badRequest()
						.body(new ApiResponse(false, "Código expirado. Solicite uno nuevo."));
			}

			// Generar token temporal para el siguiente paso
			String resetToken = UUID.randomUUID().toString();
			empleado.setResetToken(resetToken);
			empleado.setTokenExpiration(LocalDateTime.now().plusMinutes(5)); // 5 min para cambiar password
			personaEmpleadoService.guardar(empleado);

			return ResponseEntity.ok()
					.body(new ista.M4A2.dto.VerifyCodeResponse(true, "Código válido", resetToken));

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse(false, "Error al verificar código"));
		}
	}

	@PostMapping("/reset-password-with-code")
	public ResponseEntity<ApiResponse> resetPasswordWithCode(
			@RequestBody ista.M4A2.dto.ResetPasswordWithCodeRequest request) {
		try {
			// Buscar por token
			PersonaEmpleado empleado = personaEmpleadoService.findByResetToken(request.getResetToken());
			if (empleado == null) {
				return ResponseEntity.badRequest()
						.body(new ApiResponse(false, "Token inválido"));
			}

			// Verificar expiración del token
			if (empleado.getTokenExpiration().isBefore(LocalDateTime.now())) {
				return ResponseEntity.badRequest()
						.body(new ApiResponse(false, "Token expirado. Inicie el proceso nuevamente."));
			}

			// Validar nueva contraseña
			String validationMsg = PasswordValidator.validatePassword(request.getNewPassword());
			if (validationMsg != null) {
				return ResponseEntity.badRequest()
						.body(new ApiResponse(false, validationMsg));
			}

			// Actualizar contraseña
			empleado.setPassword(passwordEncoder.encode(request.getNewPassword()));
			empleado.setResetCode(null);
			empleado.setResetCodeExpiration(null);
			empleado.setResetToken(null);
			empleado.setTokenExpiration(null);
			personaEmpleadoService.guardar(empleado);

			return ResponseEntity.ok()
					.body(new ApiResponse(true, "Contraseña restablecida exitosamente"));

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse(false, "Error al restablecer contraseña"));
		}
	}

	@PostMapping("/reset-password")
	public ResponseEntity<ApiResponse> resetPassword(@RequestBody ResetPasswordRequest request) {

		try {
			// Validaciones básicas
			if (request.getToken() == null || request.getToken().isEmpty()) {
				return ResponseEntity.badRequest().body(new ApiResponse(false, "Token es obligatorio"));
			}

			// Validar nueva contraseña
			if (request.getNewPassword() == null || request.getNewPassword().isEmpty()) {
				return ResponseEntity.badRequest().body(new ApiResponse(false, "Nueva contraseña es obligatoria"));
			}

			String passwordValidationMsg = PasswordValidator.validatePassword(request.getNewPassword());
			if (passwordValidationMsg != null) {
				return ResponseEntity.badRequest().body(new ApiResponse(false, passwordValidationMsg));
			}

			// Buscar empleado por token
			PersonaEmpleado empleado = personaEmpleadoService.findByResetToken(request.getToken());
			if (empleado == null) {
				return ResponseEntity.badRequest().body(new ApiResponse(false, "Token inválido"));
			}

			// Verificar expiración del token
			if (empleado.getTokenExpiration().isBefore(LocalDateTime.now())) {
				empleado.setResetToken(null);
				empleado.setTokenExpiration(null);
				personaEmpleadoService.guardar(empleado);
				return ResponseEntity.badRequest().body(new ApiResponse(false, "Token ha expirado"));
			}

			// Actualizar contraseña
			empleado.setPassword(passwordEncoder.encode(request.getNewPassword()));
			empleado.setResetToken(null);
			empleado.setTokenExpiration(null);
			personaEmpleadoService.guardar(empleado);

			return ResponseEntity.ok(new ApiResponse(true, "Contraseña restablecida exitosamente"));
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse(false, "Error al procesar la solicitud"));
		}
	}

	/**
	 * Endpoint para cambiar contraseña temporal de empleado
	 * POST /api/auth/empleado/change-temporary-password
	 * 
	 * Este endpoint permite a un empleado cambiar su contraseña temporal
	 * después del primer login. Requiere autenticación vía JWT token.
	 */
	@PostMapping("/change-temporary-password")
	public ResponseEntity<ApiResponse> changeTemporaryPassword(
			@RequestBody ista.M4A2.dto.ChangeTemporaryPasswordRequest request,
			@org.springframework.web.bind.annotation.RequestHeader("Authorization") String authHeader) {
		try {
			// Extraer token JWT del header Authorization
			if (authHeader == null || !authHeader.startsWith("Bearer ")) {
				return ResponseEntity.badRequest()
						.body(new ApiResponse(false, "Token de autorización inválido"));
			}
			String token = authHeader.substring(7); // Remover "Bearer "
			// Buscar empleado por correo del request
			PersonaEmpleado empleado = null;
			try {
				empleado = personaEmpleadoService.obtenerPorCorreo(request.getCorreo());
			} catch (RuntimeException e) {
				return ResponseEntity.badRequest()
						.body(new ApiResponse(false, "Usuario no encontrado"));
			}
			if (empleado == null) {
				return ResponseEntity.badRequest()
						.body(new ApiResponse(false, "Usuario no encontrado"));
			}
			// Verificar que requiera cambio de contraseña
			if (empleado.getRequirePasswordChange() == null || !empleado.getRequirePasswordChange()) {
				return ResponseEntity.badRequest()
						.body(new ApiResponse(false, "No se requiere cambio de contraseña"));
			}
			// Validar contraseña actual
			if (!passwordEncoder.matches(request.getTemporaryPassword(), empleado.getPassword())) {
				return ResponseEntity.badRequest()
						.body(new ApiResponse(false, "Contraseña actual incorrecta"));
			}
			// Validar nueva contraseña
			String validationMsg = PasswordValidator.validatePassword(request.getNewPassword());
			if (validationMsg != null) {
				return ResponseEntity.badRequest()
						.body(new ApiResponse(false, validationMsg));
			}
			// Actualizar contraseña y desactivar flag
			empleado.setPassword(passwordEncoder.encode(request.getNewPassword()));
			empleado.setRequirePasswordChange(false);
			personaEmpleadoService.guardar(empleado);
			return ResponseEntity.ok()
					.body(new ApiResponse(true, "Contraseña actualizada exitosamente"));
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse(false, "Error al cambiar contraseña: " + e.getMessage()));
		}
	}
}