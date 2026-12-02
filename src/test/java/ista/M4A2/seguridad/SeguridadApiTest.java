package ista.M4A2.seguridad;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import ista.M4A2.config.authenticator.JwtTokenProvider;
import ista.M4A2.models.dao.IPersonaPacienteDao;
import ista.M4A2.models.dao.IReservaDao;
import ista.M4A2.models.entity.PersonaPaciente;

/**
 * Pruebas de integración de la seguridad de la API, con la cadena real de Spring Security,
 * el filtro JWT y una base H2 en memoria.
 *
 * Cubre los tres niveles de protección:
 * 1. Sin token o con un token inválido: 401.
 * 2. Con un rol sin permiso para la ruta: 403.
 * 3. Control por dueño: una paciente solo ve sus propios datos (403 si pide los de otra).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SeguridadApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JwtTokenProvider jwt;

    @Autowired
    private IPersonaPacienteDao pacienteDao;

    @Autowired
    private IReservaDao reservaDao;

    private Long idAna;
    private Long idBeatriz;

    @BeforeEach
    void crearPacientes() {
        reservaDao.deleteAll();
        pacienteDao.deleteAll();
        idAna = pacienteDao.save(paciente("ana@lactacare.test", "9900000001", "Ana")).getId();
        idBeatriz = pacienteDao.save(paciente("beatriz@lactacare.test", "9900000002", "Beatriz")).getId();
    }

    // ------------------------------------------------------------------
    // 1. Autenticación: 401
    // ------------------------------------------------------------------

    @Nested
    class SinSesion {

        @Test
        void listadoDePacientesSinTokenResponde401() throws Exception {
            mvc.perform(get("/api/pacientes/listar-dto"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void perfilDePacienteSinTokenResponde401() throws Exception {
            mvc.perform(get("/api/movil/perfil/paciente/{id}", idAna))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void tokenAlteradoResponde401() throws Exception {
            String token = jwt.generateToken(idAna, "PACIENTE", "PACIENTE", "ana@lactacare.test");
            String alterado = token.substring(0, token.length() - 4) + "abcd";

            mvc.perform(get("/api/movil/perfil/paciente/{id}", idAna)
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + alterado))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void tokenSinPrefijoBearerResponde401() throws Exception {
            String token = jwt.generateToken(idAna, "PACIENTE", "PACIENTE", "ana@lactacare.test");

            mvc.perform(get("/api/movil/perfil/paciente/{id}", idAna)
                            .header(HttpHeaders.AUTHORIZATION, token))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void documentacionSwaggerEsPublica() throws Exception {
            mvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk());
        }
    }

    // ------------------------------------------------------------------
    // 2. Permisos por rol: 403
    // ------------------------------------------------------------------

    @Nested
    class PermisosPorRol {

        @Test
        void pacienteNoPuedeListarPacientes() throws Exception {
            mvc.perform(get("/api/pacientes/listar-dto").header(HttpHeaders.AUTHORIZATION, comoPaciente(idAna)))
                    .andExpect(status().isForbidden());
        }

        @Test
        void medicoSiPuedeListarPacientes() throws Exception {
            mvc.perform(get("/api/pacientes/listar-dto").header(HttpHeaders.AUTHORIZATION, comoMedico()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2));
        }

        @Test
        void pacienteNoPuedeEntrarAlPanelDelMedico() throws Exception {
            mvc.perform(get("/api/movil/doctor/solicitudes-retiro").header(HttpHeaders.AUTHORIZATION, comoPaciente(idAna)))
                    .andExpect(status().isForbidden());
        }

        @Test
        void medicoNoPuedeGestionarEmpleados() throws Exception {
            mvc.perform(get("/api/admin/empleados/listar-doctores").header(HttpHeaders.AUTHORIZATION, comoMedico()))
                    .andExpect(status().isForbidden());
        }

        @Test
        void administradorSiPuedeGestionarEmpleados() throws Exception {
            mvc.perform(get("/api/admin/empleados/listar-doctores").header(HttpHeaders.AUTHORIZATION, comoAdmin()))
                    .andExpect(status().isOk());
        }

        @Test
        void pacienteNoPuedeVerElListadoGeneralDeReservas() throws Exception {
            mvc.perform(get("/api/reservas").header(HttpHeaders.AUTHORIZATION, comoPaciente(idAna)))
                    .andExpect(status().isForbidden());
        }
    }

    // ------------------------------------------------------------------
    // 3. Control por dueño (AccesoPaciente)
    // ------------------------------------------------------------------

    @Nested
    class ControlPorDueno {

        @Test
        void pacienteVeSuPropioPerfil() throws Exception {
            mvc.perform(get("/api/movil/perfil/paciente/{id}", idAna).header(HttpHeaders.AUTHORIZATION, comoPaciente(idAna)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.correo").value("ana@lactacare.test"));
        }

        @Test
        void pacienteNoPuedeVerElPerfilDeOtra() throws Exception {
            mvc.perform(get("/api/movil/perfil/paciente/{id}", idBeatriz).header(HttpHeaders.AUTHORIZATION, comoPaciente(idAna)))
                    .andExpect(status().isForbidden());
        }

        @Test
        void medicoPuedeVerElPerfilDeCualquierPaciente() throws Exception {
            mvc.perform(get("/api/movil/perfil/paciente/{id}", idBeatriz).header(HttpHeaders.AUTHORIZATION, comoMedico()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.correo").value("beatriz@lactacare.test"));
        }

        @Test
        void pacienteVeSusPropiasReservas() throws Exception {
            mvc.perform(get("/api/reservas/paciente/{id}", idAna).header(HttpHeaders.AUTHORIZATION, comoPaciente(idAna)))
                    .andExpect(status().isOk());
        }

        @Test
        void pacienteNoPuedeVerLasReservasDeOtra() throws Exception {
            mvc.perform(get("/api/reservas/paciente/{id}", idBeatriz).header(HttpHeaders.AUTHORIZATION, comoPaciente(idAna)))
                    .andExpect(status().isForbidden());
        }

        @Test
        void pacienteNoPuedeVerElInventarioDeOtra() throws Exception {
            mvc.perform(get("/api/movil/inventario/paciente/{id}", idBeatriz).header(HttpHeaders.AUTHORIZATION, comoPaciente(idAna)))
                    .andExpect(status().isForbidden());
        }

        @Test
        void pacienteNoPuedeCancelarUnaReservaQueNoEsSuya() throws Exception {
            mvc.perform(patch("/api/reservas/{id}/cancelar", 999L).header(HttpHeaders.AUTHORIZATION, comoPaciente(idAna)))
                    .andExpect(status().isForbidden());
        }
    }

    // ------------------------------------------------------------------
    // Utilidades
    // ------------------------------------------------------------------

    private String comoPaciente(Long id) {
        return "Bearer " + jwt.generateToken(id, "PACIENTE", "PACIENTE", "paciente" + id + "@lactacare.test");
    }

    private String comoMedico() {
        return "Bearer " + jwt.generateToken(100L, "EMPLEADO", "MEDICO", "medico@lactacare.test");
    }

    private String comoAdmin() {
        return "Bearer " + jwt.generateToken(200L, "EMPLEADO", "ADMINISTRADOR", "admin@lactacare.test");
    }

    private static PersonaPaciente paciente(String correo, String cedula, String nombre) {
        PersonaPaciente p = new PersonaPaciente();
        p.setCorreo(correo);
        p.setCedula(cedula);
        p.setPrimerNombre(nombre);
        p.setPrimerApellido("Prueba");
        p.setTelefono("0990000000");
        p.setFechaNacimiento(LocalDate.of(1995, 5, 10));
        p.setProfileCompleted(true);
        return p;
    }
}
