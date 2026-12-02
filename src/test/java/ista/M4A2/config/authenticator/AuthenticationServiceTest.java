package ista.M4A2.config.authenticator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import ista.M4A2.config.AuthException;
import ista.M4A2.models.entity.PersonaEmpleado;
import ista.M4A2.models.entity.PersonaPaciente;
import ista.M4A2.models.entity.Roles;

/**
 * Pruebas unitarias del inicio de sesión tradicional y del registro de pacientes.
 * Usa BCrypt real y un JwtTokenProvider real con un secreto de prueba; los repositorios son mocks.
 */
@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private PersonaPacienteRepository pacienteRepository;

    @Mock
    private PersonaEmpleadoRepository empleadoRepository;

    @Spy
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

    @Spy
    private JwtTokenProvider jwtTokenProvider = tokenProviderDePrueba();

    @InjectMocks
    private AuthenticationService servicio;

    private PersonaPaciente ana;

    @BeforeEach
    void setUp() {
        ana = new PersonaPaciente();
        ana.setId(7L);
        ana.setCorreo("ana@lactacare.test");
        ana.setPrimerNombre("Ana");
        ana.setPrimerApellido("Prueba");
        ana.setPassword(passwordEncoder.encode("Demo1234"));
    }

    // ---------------- Inicio de sesión ----------------

    @Test
    void loginDePacienteConCredencialesCorrectasDevuelveTokenConSuRol() {
        when(pacienteRepository.findByCorreo("ana@lactacare.test")).thenReturn(Optional.of(ana));

        AuthResponse respuesta = servicio.authenticateTraditional(login("  Ana@LactaCare.test ", "Demo1234"));

        assertThat(respuesta.getUserInfo().getRol()).isEqualTo("PACIENTE");
        assertThat(jwtTokenProvider.validateToken(respuesta.getAccessToken())).isTrue();
        assertThat(jwtTokenProvider.getUserIdFromToken(respuesta.getAccessToken())).isEqualTo(7L);
        assertThat(jwtTokenProvider.getRolFromToken(respuesta.getAccessToken())).isEqualTo("PACIENTE");
    }

    @Test
    void loginConContrasenaIncorrectaSeRechaza() {
        when(pacienteRepository.findByCorreo("ana@lactacare.test")).thenReturn(Optional.of(ana));

        assertThatThrownBy(() -> servicio.authenticateTraditional(login("ana@lactacare.test", "otra-clave")))
                .isInstanceOf(AuthException.class)
                .extracting("errorCode").isEqualTo("CREDENCIALES_INCORRECTAS");
    }

    @Test
    void loginConCorreoNoRegistradoSeRechaza() {
        when(pacienteRepository.findByCorreo(anyString())).thenReturn(Optional.empty());
        when(empleadoRepository.findByCorreo(anyString())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.authenticateTraditional(login("nadie@lactacare.test", "Demo1234")))
                .isInstanceOf(AuthException.class)
                .extracting("errorCode").isEqualTo("USUARIO_NO_REGISTRADO");
    }

    @Test
    void empleadoConContrasenaTemporalDebeCambiarlaAntesDeEntrar() {
        PersonaEmpleado medico = empleado("medico@lactacare.test", "MEDICO");
        medico.setRequirePasswordChange(true);
        when(pacienteRepository.findByCorreo(anyString())).thenReturn(Optional.empty());
        when(empleadoRepository.findByCorreo("medico@lactacare.test")).thenReturn(Optional.of(medico));

        assertThatThrownBy(() -> servicio.authenticateTraditional(login("medico@lactacare.test", "Demo1234")))
                .isInstanceOf(AuthException.class)
                .extracting("errorCode").isEqualTo("REQUIRE_PASSWORD_CHANGE");
    }

    @Test
    void loginDeEmpleadoDevuelveElRolDeSuCuenta() {
        PersonaEmpleado admin = empleado("admin@lactacare.test", "ADMINISTRADOR");
        when(pacienteRepository.findByCorreo(anyString())).thenReturn(Optional.empty());
        when(empleadoRepository.findByCorreo("admin@lactacare.test")).thenReturn(Optional.of(admin));

        AuthResponse respuesta = servicio.authenticateTraditional(login("admin@lactacare.test", "Demo1234"));

        assertThat(jwtTokenProvider.getRolFromToken(respuesta.getAccessToken())).isEqualTo("ADMINISTRADOR");
        assertThat(jwtTokenProvider.getUserTypeFromToken(respuesta.getAccessToken())).isEqualTo("EMPLEADO");
    }

    // ---------------- Registro de paciente ----------------

    @Test
    void registroGuardaLaContrasenaConHashYElCorreoEnMinusculas() {
        when(pacienteRepository.save(any(PersonaPaciente.class))).thenAnswer(inv -> {
            PersonaPaciente p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });

        servicio.registerPaciente(registro("Nueva@LactaCare.test", LocalDate.now().minusYears(25)));

        ArgumentCaptor<PersonaPaciente> guardada = ArgumentCaptor.forClass(PersonaPaciente.class);
        verify(pacienteRepository).save(guardada.capture());
        assertThat(guardada.getValue().getCorreo()).isEqualTo("nueva@lactacare.test");
        assertThat(guardada.getValue().getPassword()).isNotEqualTo("Demo1234");
        assertThat(passwordEncoder.matches("Demo1234", guardada.getValue().getPassword())).isTrue();
    }

    @Test
    void registroConCorreoDuplicadoSeRechaza() {
        when(pacienteRepository.existsByCorreo("ana@lactacare.test")).thenReturn(true);

        assertThatThrownBy(() -> servicio.registerPaciente(registro("ana@lactacare.test", LocalDate.now().minusYears(25))))
                .isInstanceOf(AuthException.class)
                .extracting("errorCode").isEqualTo("CORREO_DUPLICADO");
        verify(pacienteRepository, never()).save(any());
    }

    @Test
    void registroDeMenorDeEdadSeRechaza() {
        assertThatThrownBy(() -> servicio.registerPaciente(registro("menor@lactacare.test", LocalDate.now().minusYears(17))))
                .isInstanceOf(AuthException.class)
                .extracting("errorCode").isEqualTo("VALIDATION_ERROR");
        verify(pacienteRepository, never()).save(any());
    }

    // ---------------- Utilidades ----------------

    private static JwtTokenProvider tokenProviderDePrueba() {
        JwtTokenProvider provider = new JwtTokenProvider();
        ReflectionTestUtils.setField(provider, "jwtSecret", "cHJ1ZWJhcy1sYWN0YWNhcmUtc2VjcmV0by0zMmJ5dGVz");
        ReflectionTestUtils.setField(provider, "jwtExpirationMs", 3_600_000L);
        ReflectionTestUtils.setField(provider, "jwtRefreshExpirationMs", 7_200_000L);
        provider.init();
        return provider;
    }

    private static LoginRequest login(String correo, String password) {
        LoginRequest request = new LoginRequest();
        request.setCorreo(correo);
        request.setPassword(password);
        return request;
    }

    private static RegisterPacienteRequest registro(String correo, LocalDate fechaNacimiento) {
        RegisterPacienteRequest request = new RegisterPacienteRequest();
        request.setCedula("9900000003");
        request.setPrimerNombre("Nueva");
        request.setPrimerApellido("Paciente");
        request.setCorreo(correo);
        request.setPassword("Demo1234");
        request.setTelefono("0990000000");
        request.setFechaNacimiento(fechaNacimiento.toString());
        request.setDiscapacidad("ninguna");
        return request;
    }

    private PersonaEmpleado empleado(String correo, String rol) {
        Roles roles = new Roles();
        roles.setNombreRol(rol);
        PersonaEmpleado e = new PersonaEmpleado();
        e.setIdPerEmpleado(3);
        e.setCorreo(correo);
        e.setPrimerNombre("Personal");
        e.setPrimerApellido("Prueba");
        e.setPassword(passwordEncoder.encode("Demo1234"));
        e.setRol(roles);
        return e;
    }
}
