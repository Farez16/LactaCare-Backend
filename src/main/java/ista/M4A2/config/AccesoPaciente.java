package ista.M4A2.config;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import ista.M4A2.models.dao.IContenedorLecheDao;
import ista.M4A2.models.dao.IReservaDao;

/**
 * Control por dueño: una paciente solo puede ver o cambiar sus propios datos.
 * El personal (médico y administrador) no pasa por esta restricción; sus permisos
 * se definen por ruta en SecurityConfig.
 * Si se niega el acceso lanza AccessDeniedException (GlobalExceptionHandler responde 403).
 */
@Component
public class AccesoPaciente {

    private final IReservaDao reservaDao;
    private final IContenedorLecheDao contenedorDao;

    public AccesoPaciente(IReservaDao reservaDao, IContenedorLecheDao contenedorDao) {
        this.reservaDao = reservaDao;
        this.contenedorDao = contenedorDao;
    }

    /** La paciente del token debe ser idPaciente. */
    public void verificar(Long idPaciente) {
        UsuarioToken usuario = pacienteActual();
        if (usuario != null && (idPaciente == null || !idPaciente.equals(usuario.id()))) {
            throw new AccessDeniedException("Solo puedes acceder a tus propios datos.");
        }
    }

    /** La reserva debe ser de la paciente del token. */
    public void verificarReserva(Long idReserva) {
        if (pacienteActual() != null) {
            verificar(reservaDao.findIdPacienteByReserva(idReserva));
        }
    }

    /** El contenedor debe ser de la paciente del token. */
    public void verificarContenedor(Long idContenedor) {
        if (pacienteActual() != null) {
            verificar(contenedorDao.findIdPacienteByContenedor(idContenedor));
        }
    }

    /** Datos del token si quien llama es una paciente; null si es personal de salud. */
    private UsuarioToken pacienteActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getDetails() instanceof UsuarioToken usuario)) {
            throw new AccessDeniedException("Sesión no válida.");
        }
        return "PACIENTE".equalsIgnoreCase(usuario.rol()) ? usuario : null;
    }
}
