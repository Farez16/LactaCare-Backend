package ista.M4A2.MOVIL;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ista.M4A2.models.entity.PersonaPaciente;
import ista.M4A2.models.services.serv.IPersonaPacienteService;

@RestController
@RequestMapping("/api/movil/perfil")
@CrossOrigin(origins = "*")
public class PerfilMovilController {

    @org.springframework.beans.factory.annotation.Autowired
    private ista.M4A2.config.AccesoPaciente accesoPaciente;


    @Autowired
    private IPersonaPacienteService pacienteService;

    // GET: Obtener perfil completo del paciente
    @GetMapping("/paciente/{id}")
    public ResponseEntity<PacientePerfilDTO> obtenerPerfil(@PathVariable Long id) {
        accesoPaciente.verificar(id);
        PersonaPaciente paciente = pacienteService.findById(id);

        if (paciente == null) {
            return ResponseEntity.notFound().build();
        }

        PacientePerfilDTO dto = new PacientePerfilDTO();
        dto.setId(paciente.getId());
        dto.setCedula(paciente.getCedula());
        dto.setImagenPerfil(paciente.getImagenPerfil());
        dto.setPrimerNombre(paciente.getPrimerNombre());
        dto.setSegundoNombre(paciente.getSegundoNombre());
        dto.setPrimerApellido(paciente.getPrimerApellido());
        dto.setSegundoApellido(paciente.getSegundoApellido());
        dto.setCorreo(paciente.getCorreo());
        dto.setTelefono(paciente.getTelefono());
        dto.setFechaNacimiento(paciente.getFechaNacimiento());

        return ResponseEntity.ok(dto);
    }

    // PUT: Actualizar perfil del paciente
    @PutMapping("/paciente/{id}")
    public ResponseEntity<?> actualizarPerfil(
            @PathVariable Long id,
            @RequestBody ActualizarPerfilRequest request) {
        accesoPaciente.verificar(id);
        PersonaPaciente paciente = pacienteService.findById(id);

        if (paciente == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            // Actualizar solo campos permitidos
            if (request.getPrimerNombre() != null && !request.getPrimerNombre().trim().isEmpty()) {
                paciente.setPrimerNombre(request.getPrimerNombre());
            }
            if (request.getSegundoNombre() != null) {
                paciente.setSegundoNombre(request.getSegundoNombre());
            }
            if (request.getTelefono() != null) {
                paciente.setTelefono(request.getTelefono());
            }
            if (request.getImagenPerfil() != null) {
                paciente.setImagenPerfil(request.getImagenPerfil());
            }

            pacienteService.save(paciente);

            Map<String, Object> response = new HashMap<>();
            response.put("mensaje", "Perfil actualizado exitosamente");
            response.put("id", paciente.getId());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al actualizar perfil: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
