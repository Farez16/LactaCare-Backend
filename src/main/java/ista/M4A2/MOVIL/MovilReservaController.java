package ista.M4A2.MOVIL;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ista.M4A2.models.dto.ReservaDTO;
import ista.M4A2.models.entity.Reserva;
import ista.M4A2.models.services.serv.IReservaService;

@RestController
@RequestMapping("/api/movil/reservas")
@CrossOrigin(origins = "*")
public class MovilReservaController {

    @Autowired
    private IReservaService reservaService;

    // LISTAR TODAS (Para App Móvil - Flattened DTO)
    @GetMapping
    public ResponseEntity<List<ReservaDTO>> index() {
        List<Reserva> reservas = reservaService.findAll();
        List<ReservaDTO> dtos = reservas.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    // LISTAR POR PACIENTE (Reutiliza lógica existente si es segura, o mappeamos
    // aquí también)
    // Pero la lógica existente en servicio devuelve DTO directo, así que es segura.
    // Podemos crear endpoint proxy si quisiéramos centralizar.

    // Helper simple para convertir
    private ReservaDTO convertToDTO(Reserva reserva) {
        ReservaDTO dto = new ReservaDTO();
        dto.setIdReserva(reserva.getId());
        dto.setEstado(reserva.getEstado());
        dto.setFecha(reserva.getFecha());
        dto.setHoraInicio(reserva.getHoraInicio());
        dto.setHoraFin(reserva.getHoraFin());

        if (reserva.getPersonaPaciente() != null) {
            dto.setIdPaciente(reserva.getPersonaPaciente().getId());
            dto.setNombrePaciente(reserva.getPersonaPaciente().getPrimerNombre());
            dto.setApellidoPaciente(reserva.getPersonaPaciente().getPrimerApellido());
        }

        if (reserva.getSalaLactancia() != null) {
            dto.setIdSala(reserva.getSalaLactancia().getIdLactario());
            dto.setNombreSala(reserva.getSalaLactancia().getNombreCMedico());
            if (reserva.getSalaLactancia().getInstitucion() != null) {
                dto.setNombreInstitucion(reserva.getSalaLactancia().getInstitucion().getNombreInstitucion());
            }
        }
        return dto;
    }
}