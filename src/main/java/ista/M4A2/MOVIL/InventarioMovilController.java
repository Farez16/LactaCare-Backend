package ista.M4A2.MOVIL;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ista.M4A2.models.entity.Atencion;
import ista.M4A2.models.entity.ContenedorLeche;
import ista.M4A2.models.entity.Cubiculos;
import ista.M4A2.models.entity.Reserva;
import ista.M4A2.models.services.serv.IAtencionService;
import ista.M4A2.models.services.serv.IContenedorLecheService;
import ista.M4A2.models.services.serv.ICubiculosService;
import ista.M4A2.models.services.serv.IReservaService;

/**
 * Controlador para el módulo de Inventario de la app móvil
 * Ubicado en paquete MOVIL (zona segura) según estrategia de backend
 * 
 * Cumple con REQUERIMIENTOS.md Sección 3.E:
 * - Devuelve solo contenedores del paciente autenticado
 * - Incluye campos para filtros (estado)
 * - Incluye campos para validación de caducidad
 * 
 * Ruta de datos: Paciente -> Reservas -> Atenciones -> ContenedoresLeche
 */
@RestController
@RequestMapping("/api/movil")
@CrossOrigin(origins = "*")
public class InventarioMovilController {

    @org.springframework.beans.factory.annotation.Autowired
    private ista.M4A2.config.AccesoPaciente accesoPaciente;


    @Autowired
    private IReservaService reservaService;

    @Autowired
    private ICubiculosService cubiculosService;

    @Autowired
    private IContenedorLecheService contenedorLecheService;

    @Autowired
    private IAtencionService atencionService; // Added injection

    /**
     * Obtiene el inventario de contenedores de leche de un paciente específico
     * 
     * Lógica:
     * 1. Busca todas las reservas del paciente
     * 2. Obtiene las atenciones asociadas a esas reservas
     * 3. Extrae los contenedores de leche de esas atenciones
     * 4. Convierte a DTO para la app móvil
     * 
     * @param idPaciente ID del paciente
     * @return Lista de ContenedorLecheDTO del paciente
     */
    /**
     * Obtiene el inventario de contenedores de leche de un paciente específico
     * 
     * @param idPaciente ID del paciente
     * @return ResponseEntity con lista de ContenedorLecheDTO o error
     */
    @GetMapping("/inventario/paciente/{idPaciente}")
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public ResponseEntity<List<ContenedorLecheDTO>> obtenerInventarioPaciente(@PathVariable Long idPaciente) {
        accesoPaciente.verificar(idPaciente);
        try {
            // 1. Buscar todas las reservas del paciente
            List<Reserva> reservas = reservaService.findAll()
                    .stream()
                    .filter(r -> r.getPersonaPaciente() != null &&
                            r.getPersonaPaciente().getId().equals(idPaciente))
                    .collect(Collectors.toList());

            if (reservas.isEmpty()) {
                return ResponseEntity.ok(Collections.emptyList());
            }

            // 2. Obtener todas las atenciones de esas reservas y sus contenedores
            List<ContenedorLecheDTO> contenedoresDTO = new ArrayList<>();

            for (Reserva reserva : reservas) {
                List<Atencion> atenciones = atencionService.findAll()
                        .stream()
                        .filter(a -> a.getReserva() != null &&
                                a.getReserva().getId().equals(reserva.getId()))
                        .collect(Collectors.toList());

                // 3. Convertir contenedores a DTO
                for (Atencion atencion : atenciones) {
                    if (atencion.getContenedoresLeche() != null) {
                        for (ContenedorLeche contenedor : atencion.getContenedoresLeche()) {
                            ContenedorLecheDTO dto = new ContenedorLecheDTO(
                                    contenedor.getId(),
                                    contenedor.getEstado(),
                                    contenedor.getCantidadMililitros(),
                                    contenedor.getFechaHoraExtraccion(),
                                    contenedor.getFechaHoraCaducidad());
                            contenedoresDTO.add(dto);
                        }
                    }
                }
            }

            return ResponseEntity.ok(contenedoresDTO);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.emptyList());
        }
    }

    /**
     * Obtiene la lista de cubículos disponibles de una sala específica
     * Devuelve DTO para evitar LazyInitializationException
     * 
     * @param idSala ID de la sala de lactancia
     * @return Lista de CubiculoDTO
     */
    @GetMapping("/cubiculos/sala/{idSala}")
    public ResponseEntity<List<CubiculoDTO>> obtenerCubiculosPorSala(
            @PathVariable Long idSala) {

        try {
            // Obtener cubículos de la sala
            List<Cubiculos> cubiculos = cubiculosService.findBySalaLactanciaId(idSala);

            // Convertir a DTO SIN acceder a Sala_Lactancia (evita
            // LazyInitializationException)
            List<CubiculoDTO> cubiculosDTO = new ArrayList<>();

            for (Cubiculos cubiculo : cubiculos) {
                CubiculoDTO dto = new CubiculoDTO(
                        cubiculo.getId(),
                        cubiculo.getNombreCb(),
                        "DISPONIBLE".equals(cubiculo.getEstadoCb()),
                        idSala, // Usamos el idSala del parámetro
                        null // No accedemos a nombreSala para evitar LazyInitializationException
                );
                cubiculosDTO.add(dto);
            }

            return ResponseEntity.ok(cubiculosDTO);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Retira un contenedor de leche cambiando su estado a "Retirada"
     * 
     * Cumple con REQUERIMIENTOS.md Sección 3.E:
     * - Solo permite retirar contenedores en estado "Refrigerada" o "Congelada"
     * - Actualiza el estado a "Retirada"
     * 
     * @param idContenedor ID del contenedor a retirar
     * @return ResponseEntity con mensaje de éxito o error
     */
    @PatchMapping("/inventario/contenedor/{idContenedor}/solicitar-retiro")
    public ResponseEntity<?> solicitarRetiro(@PathVariable Long idContenedor) {
        accesoPaciente.verificarContenedor(idContenedor);

        try {
            // 1. Buscar el contenedor
            ContenedorLeche contenedor = contenedorLecheService.findById(idContenedor);

            if (contenedor == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(java.util.Map.of("error", "Contenedor no encontrado"));
            }

            // 2. Validar que el estado sea "REFRIGERADA"
            String estadoActual = contenedor.getEstado();

            if (!"REFRIGERADA".equals(estadoActual)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(java.util.Map.of(
                                "error", "Solo se pueden solicitar contenedores en estado REFRIGERADA",
                                "estadoActual", estadoActual));
            }

            // 3. Validar que NO esté caducado
            if (contenedor.getFechaHoraCaducidad() != null &&
                    contenedor.getFechaHoraCaducidad().isBefore(java.time.LocalDateTime.now())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(java.util.Map.of(
                                "error", "El contenedor está caducado y no puede solicitarse para retiro",
                                "fechaCaducidad", contenedor.getFechaHoraCaducidad().toString()));
            }

            // 4. Cambiar estado a "POR RETIRAR" (el doctor debe confirmar después)
            contenedor.setEstado("POR RETIRAR");

            // 5. Guardar cambios
            contenedorLecheService.save(contenedor);

            // 6. Retornar éxito con información detallada
            return ResponseEntity.ok(java.util.Map.of(
                    "mensaje", "Solicitud de retiro enviada exitosamente",
                    "idContenedor", contenedor.getId(),
                    "nuevoEstado", "POR RETIRAR",
                    "cantidadMl", contenedor.getCantidadMililitros()));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(java.util.Map.of("error", "Error al solicitar retiro: " + e.getMessage()));
        }
    }
}
