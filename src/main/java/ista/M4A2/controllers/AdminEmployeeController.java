package ista.M4A2.controllers;

import ista.M4A2.models.entity.PersonaEmpleado;
import ista.M4A2.models.entity.Roles;
import ista.M4A2.models.services.serv.PersonaEmpleadoService;
import ista.M4A2.models.services.serv.RolesService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.validation.Valid;
import ista.M4A2.config.authenticator.JwtTokenProvider;
import ista.M4A2.config.authenticator.PersonaEmpleadoRepository;
import ista.M4A2.config.authenticator.PersonaPacienteRepository; // Importante para validar cruce
import ista.M4A2.dto.CambiarPasswordInicialRequest;
import ista.M4A2.dto.CrearEmpleadoRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.List;
import ista.M4A2.dto.UsuarioResponse;

@RestController
@RequestMapping("/api/admin/empleados")
@CrossOrigin(origins = "*")
public class AdminEmployeeController {

    @Autowired
    private PersonaEmpleadoService empleadoService;
    @Autowired
    private PersonaEmpleadoRepository empleadoRepository;
    @Autowired
    private PersonaPacienteRepository pacienteRepository;
    @Autowired
    private RolesService rolesService;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JavaMailSender mailSender;

    // AGREGA ESTA INYECCIÓN para poder generar el token al finalizar
    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    // --- Endpoint 1: Crear Empleado (Solo Admin) ---
    @PostMapping("/crear")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> crearEmpleado(@Valid @RequestBody CrearEmpleadoRequest request) {
        try {
            // 1. Validar unicidad
            if (empleadoRepository.existsByCorreo(request.getCorreo()) ||
                    pacienteRepository.existsByCorreo(request.getCorreo())) {
                return ResponseEntity.badRequest().body(Map.of("message", "El correo ya está registrado."));
            }
            if (empleadoRepository.existsByCedula(request.getCedula()) ||
                    pacienteRepository.existsByCedula(request.getCedula())) {
                return ResponseEntity.badRequest().body(Map.of("message", "La cédula ya está registrada."));
            }

            // 2. Generar contraseña temporal
            String tempPassword = generarPasswordTemporal();

            // 3. Crear entidad
            PersonaEmpleado nuevo = new PersonaEmpleado();
            nuevo.setCedula(request.getCedula());
            nuevo.setPrimerNombre(request.getPrimerNombre());
            nuevo.setSegundoNombre(request.getSegundoNombre());
            nuevo.setPrimerApellido(request.getPrimerApellido());
            nuevo.setSegundoApellido(request.getSegundoApellido());
            nuevo.setCorreo(request.getCorreo().toLowerCase());
            nuevo.setTelefono(request.getTelefono());
            nuevo.setFechaNacimiento(request.getFechaNacimiento());

            // Seguridad inicial
            nuevo.setPassword(passwordEncoder.encode(tempPassword));
            nuevo.setRequirePasswordChange(true); // Usar nuevo campo
            nuevo.setProfileCompleted(true);
            nuevo.setAuthProvider(PersonaEmpleado.AuthProvider.LOCAL);
            nuevo.setAccountStatus(PersonaEmpleado.AccountStatus.ACTIVE);

            Roles rol = rolesService.obtenerPorNombre(request.getRol());
            nuevo.setRol(rol);

            empleadoService.guardar(nuevo);

            // 4. Enviar correo
            enviarCorreoBienvenida(nuevo.getCorreo(), nuevo.getPrimerNombre(), tempPassword, request.getRol());

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Empleado creado exitosamente."));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of("message", "Error interno: " + e.getMessage()));
        }
    }

    // --- Endpoint 2: Cambiar Contraseña Inicial (Público/Sin Token previo) ---
    // ESTE ES EL MÉTODO QUE TE FALTABA
    @PostMapping("/cambiar-password-inicial")
    public ResponseEntity<?> cambiarPasswordInicial(@RequestBody CambiarPasswordInicialRequest request) {
        try {
            // 1. Buscar usuario
            PersonaEmpleado empleado = empleadoService.obtenerPorCorreo(request.getCorreo());

            // 2. Validar contraseña temporal actual
            if (!passwordEncoder.matches(request.getPasswordActual(), empleado.getPassword())) {
                return ResponseEntity.badRequest().body(Map.of("message", "La contraseña temporal es incorrecta."));
            }

            // 3. Verificar que realmente necesite cambio
            if (!Boolean.TRUE.equals(empleado.getRequirePasswordChange())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Esta cuenta ya ha sido activada anteriormente."));
            }

            // 4. Actualizar contraseña
            empleado.setPassword(passwordEncoder.encode(request.getNuevaPassword()));
            empleado.setRequirePasswordChange(false); // Marcar como cambiada
            empleado.setAccountStatus(PersonaEmpleado.AccountStatus.ACTIVE);

            empleadoService.guardar(empleado);

            // 5. Generar Token JWT Automáticamente (Login exitoso)
            String accessToken = jwtTokenProvider.generateToken(
                    empleado.getIdPerEmpleado().longValue(),
                    "EMPLEADO",
                    empleado.getRol().getNombreRol(),
                    empleado.getCorreo());

            // Opcional: Generar refresh token si tu provider lo soporta
            String refreshToken = jwtTokenProvider.generateRefreshToken(
                    empleado.getIdPerEmpleado().longValue(),
                    "EMPLEADO");

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Contraseña actualizada. Sesión iniciada.");
            response.put("accessToken", accessToken);
            response.put("refreshToken", refreshToken);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Usuario no encontrado."));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Error al procesar solicitud."));
        }
    }

    // --- Endpoint para listar ADMINISTRADORES ---
    @GetMapping("/listar-administradores")
    @PreAuthorize("hasRole('ADMINISTRADOR')") // Solo un admin puede ver a otros admins
    public ResponseEntity<List<UsuarioResponse>> listarAdministradores() {
        try {
            // ID Rol Administrador = 3
            List<PersonaEmpleado> admins = empleadoService.obtenerPorRol(1);

            // Convertimos Entidad -> DTO
            List<UsuarioResponse> respuesta = admins.stream()
                    .map(emp -> new UsuarioResponse(
                            emp.getIdPerEmpleado().longValue(),
                            emp.getCedula(),
                            emp.getPrimerNombre() + " " + emp.getPrimerApellido(),
                            emp.getCorreo(),
                            emp.getTelefono(),
                            emp.getRol().getNombreRol(),
                            emp.getPerfilEmpleadoImg()))
                    .collect(Collectors.toList());

            return ResponseEntity.ok(respuesta);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // --- Endpoint para listar DOCTORES ---
    @GetMapping("/listar-doctores")
    @PreAuthorize("hasRole('ADMINISTRADOR')") // Solo un admin gestiona doctores
    public ResponseEntity<List<UsuarioResponse>> listarDoctores() {
        try {
            // ID Rol Doctor = 2
            List<PersonaEmpleado> doctores = empleadoService.obtenerPorRol(2);

            List<UsuarioResponse> respuesta = doctores.stream()
                    .map(emp -> new UsuarioResponse(
                            emp.getIdPerEmpleado().longValue(),
                            emp.getCedula(),
                            emp.getPrimerNombre() + " " + emp.getPrimerApellido(),
                            emp.getCorreo(),
                            emp.getTelefono(),
                            emp.getRol().getNombreRol(),
                            emp.getPerfilEmpleadoImg()))
                    .collect(Collectors.toList());

            return ResponseEntity.ok(respuesta);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    // --- Métodos Privados ---

    private String generarPasswordTemporal() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@#$";
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++)
            sb.append(chars.charAt(random.nextInt(chars.length())));
        return sb.toString();
    }

    @Async 
    public void enviarCorreoBienvenida(String email, String nombre, String tempPass, String rol) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            // 'true' para multipart (necesario para HTML), 'UTF-8' para tildes y ñ
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setTo(email);
            helper.setSubject("Bienvenido a LactaCare - Credenciales de Acceso");

            // Diseño HTML profesional
            String htmlContent = """
                <div style="font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; max-width: 600px; margin: 0 auto; background-color: #ffffff; border: 1px solid #e0e0e0; border-radius: 8px;">
                    
                    <div style="background-color: #007bff; padding: 20px; border-radius: 8px 8px 0 0; text-align: center;">
                        <h1 style="color: #ffffff; margin: 0; font-size: 24px;">Bienvenido a LactaCare</h1>
                    </div>

                    <div style="padding: 30px;">
                        <p style="font-size: 16px; color: #333;">Hola <strong>%s</strong>,</p>
                        
                        <p style="font-size: 15px; color: #555; line-height: 1.5;">
                            Tu cuenta ha sido creada exitosamente con el rol de: 
                            <span style="background-color: #e9ecef; padding: 2px 6px; border-radius: 4px; color: #495057; font-weight: bold;">%s</span>.
                        </p>

                        <div style="background-color: #f8f9fa; border-left: 5px solid #007bff; padding: 15px; margin: 25px 0;">
                            <p style="margin: 5px 0; font-size: 14px; color: #666;">Tu usuario:</p>
                            <p style="margin: 0 0 15px 0; font-size: 16px; font-weight: bold; color: #333;">%s</p>
                            
                            <p style="margin: 5px 0; font-size: 14px; color: #666;">Tu contraseña temporal:</p>
                            <p style="margin: 0; font-size: 18px; font-weight: bold; color: #d9534f; letter-spacing: 1px; font-family: monospace;">%s</p>
                        </div>

                        <h3 style="color: #333; font-size: 18px; margin-top: 30px;">¿Cómo ingresar?</h3>
                        <p style="color: #666; font-size: 14px;">Tienes dos opciones disponibles en la App:</p>
                        
                        <table width="100%%" style="margin-top: 15px;">
                            <tr>
                                <td width="50%%" style="padding-right: 10px; vertical-align: top;">
                                    <div style="border: 1px solid #ddd; padding: 15px; border-radius: 6px; height: 100%%;">
                                        <strong style="color: #4285F4;">Opción 1 (Recomendada)</strong>
                                        <p style="font-size: 13px; color: #555;">Usa el botón <strong>"Ingresar con Google"</strong>. Es más rápido y no necesitas recordar la contraseña.</p>
                                    </div>
                                </td>
                                <td width="50%%" style="padding-left: 10px; vertical-align: top;">
                                    <div style="border: 1px solid #ddd; padding: 15px; border-radius: 6px; height: 100%%;">
                                        <strong style="color: #333;">Opción 2 (Estándar)</strong>
                                        <p style="font-size: 13px; color: #555;">Ingresa el correo y la contraseña temporal de arriba. El sistema te pedirá cambiarla al entrar.</p>
                                    </div>
                                </td>
                            </tr>
                        </table>
                    </div>

                    <div style="background-color: #f1f1f1; padding: 15px; text-align: center; border-radius: 0 0 8px 8px; font-size: 12px; color: #888;">
                        <p style="margin: 0;">Este es un mensaje automático, por favor no responder.</p>
                        <p style="margin: 5px 0;">&copy; Equipo LactaCare</p>
                    </div>
                </div>
                """.formatted(nombre, rol, email, tempPass);

            helper.setText(htmlContent, true); // true = enviar como HTML
            mailSender.send(message);

        } catch (MessagingException e) {
            // En producción, usa un Logger aquí en lugar de printStackTrace
            e.printStackTrace();
        }
    }
}