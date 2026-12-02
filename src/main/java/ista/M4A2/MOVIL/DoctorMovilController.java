package ista.M4A2.MOVIL;

import ista.M4A2.models.entity.*;
import ista.M4A2.models.services.serv.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Controlador específico para la app móvil - Módulo Doctor
 * Devuelve DTOs en lugar de entidades para evitar LazyInitializationException
 */
@RestController
@RequestMapping("/api/movil/doctor")
@CrossOrigin(origins = "*")
public class DoctorMovilController {

        @Autowired
        private IReservaService reservaService;

        @Autowired
        private IContenedorLecheService contenedorLecheService;

        @Autowired
        private IAtencionService atencionService;

        @Autowired
        private IUbicacion_ContenedorService ubicacionContenedorService;

        @Autowired
        private IRefrigeradorService refrigeradorService;

        @Autowired
        private PersonaEmpleadoService empleadoService;

        @Autowired
        private ISala_LactanciaService salaLactanciaService;

        @Autowired
        private ista.M4A2.services.EstadisticasDoctorService estadisticasDoctorService;

        /**
         * Obtener agenda del doctor por fecha
         * GET /api/movil/doctor/agenda/{fecha}
         * 
         * @param fecha Fecha en formato yyyy-MM-dd
         * @return Lista de reservas como DTOs
         */
        @GetMapping("/agenda/{fecha}")
        @org.springframework.transaction.annotation.Transactional(readOnly = true)
        public ResponseEntity<List<DoctorReservaDTO>> obtenerAgendaPorFecha(
                        @PathVariable("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {

                List<Reserva> reservas = reservaService.findByFecha(fecha);

                // Convertir a DTOs
                List<DoctorReservaDTO> reservasDTO = reservas.stream()
                                .map(this::convertirADTO)
                                .collect(Collectors.toList());

                return ResponseEntity.ok(reservasDTO);
        }

        /**
         * Método auxiliar para convertir Reserva a DTO
         */
        private DoctorReservaDTO convertirADTO(Reserva reserva) {
                DoctorReservaDTO dto = new DoctorReservaDTO();
                dto.setId(reserva.getId());
                dto.setEstado(reserva.getEstado());
                dto.setFecha(reserva.getFecha().toString());
                dto.setHoraInicio(reserva.getHoraInicio().toString());
                dto.setHoraFin(reserva.getHoraFin().toString());

                // Datos del paciente (si existe)
                if (reserva.getPersonaPaciente() != null) {
                        DoctorReservaDTO.PacienteDTO pacienteDTO = new DoctorReservaDTO.PacienteDTO();
                        pacienteDTO.setId(reserva.getPersonaPaciente().getId());
                        pacienteDTO.setPrimerNombre(reserva.getPersonaPaciente().getPrimerNombre());
                        pacienteDTO.setSegundoNombre(reserva.getPersonaPaciente().getSegundoNombre());
                        pacienteDTO.setPrimerApellido(reserva.getPersonaPaciente().getPrimerApellido());
                        pacienteDTO.setSegundoApellido(reserva.getPersonaPaciente().getSegundoApellido());
                        pacienteDTO.setCedula(reserva.getPersonaPaciente().getCedula());
                        dto.setPaciente(pacienteDTO);
                }

                // Datos de la sala (si existe)
                if (reserva.getSalaLactancia() != null) {
                        DoctorReservaDTO.SalaDTO salaDTO = new DoctorReservaDTO.SalaDTO();
                        salaDTO.setId(reserva.getSalaLactancia().getIdLactario().intValue());
                        salaDTO.setNombre(reserva.getSalaLactancia().getNombreCMedico());
                        dto.setSala(salaDTO);
                }

                return dto;
        }

        /**
         * Obtener estadísticas del día para el home del doctor
         * GET /api/movil/doctor/estadisticas/{fecha}
         */
        @GetMapping("/estadisticas/{fecha}")
        @org.springframework.transaction.annotation.Transactional(readOnly = true)
        public ResponseEntity<DoctorEstadisticasDTO> obtenerEstadisticas(
                        @PathVariable("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {

                List<Reserva> reservasDelDia = reservaService.findByFecha(fecha);

                int citasHoy = reservasDelDia.size();
                int pendientes = (int) reservasDelDia.stream()
                                .filter(r -> "EN RESERVA".equals(r.getEstado()))
                                .count();

                // Buscar contenedores POR RETIRAR
                List<ContenedorLeche> todosContenedores = contenedorLecheService.findAll();
                int solicitudesRetiro = (int) todosContenedores.stream()
                                .filter(c -> "POR RETIRAR".equals(c.getEstado()))
                                .count();

                // Próxima reserva (la más cercana en el tiempo)
                DoctorReservaDTO proximaReserva = reservasDelDia.stream()
                                .filter(r -> "EN RESERVA".equals(r.getEstado()))
                                .min(Comparator.comparing(Reserva::getHoraInicio))
                                .map(this::convertirADTO)
                                .orElse(null);

                DoctorEstadisticasDTO stats = new DoctorEstadisticasDTO(
                                citasHoy, pendientes, 0, solicitudesRetiro, proximaReserva);

                return ResponseEntity.ok(stats);
        }

        /**
         * Obtener refrigeradores disponibles de una sala
         * GET /api/movil/doctor/refrigeradores/sala/{idSala}
         */
        @GetMapping("/refrigeradores/sala/{idSala}")
        @org.springframework.transaction.annotation.Transactional(readOnly = true)
        public ResponseEntity<List<RefrigeradorDisponibleDTO>> obtenerRefrigeradoresPorSala(
                        @PathVariable Long idSala) {

                Sala_Lactancia sala = salaLactanciaService.findById(idSala);
                if (sala == null) {
                        return ResponseEntity.notFound().build();
                }

                List<Refrigerador> refrigeradores = sala.getRefrigeradores();

                List<RefrigeradorDisponibleDTO> dtos = refrigeradores.stream()
                                .map(r -> {
                                        RefrigeradorDisponibleDTO dto = new RefrigeradorDisponibleDTO();
                                        dto.setId(r.getIdRefrigerador());
                                        dto.setNombre("Refrigerador #" + r.getIdRefrigerador());
                                        dto.setPisos(r.getPisoRefrigerador());
                                        dto.setFilas(r.getFilaRefrigerador());
                                        dto.setColumnas(r.getColumnaRefrigerador());

                                        // Obtener ubicaciones ocupadas de este refrigerador
                                        List<Ubicacion_Contenedor> todasUbicaciones = ubicacionContenedorService
                                                        .findAll();
                                        List<UbicacionOcupadaDTO> ocupadas = todasUbicaciones.stream()
                                                        .filter(u -> u.getRefrigerador() != null &&
                                                                        u.getRefrigerador().getIdRefrigerador()
                                                                                        .equals(r.getIdRefrigerador()))
                                                        .map(u -> new UbicacionOcupadaDTO(
                                                                        u.getPisoRefrigerador(),
                                                                        u.getFilaRefrigerador(),
                                                                        u.getColumnaRefrigerador()))
                                                        .collect(Collectors.toList());

                                        dto.setUbicacionesOcupadas(ocupadas);

                                        // Calcular capacidad disponible
                                        int totalEspacios = r.getPisoRefrigerador() * r.getFilaRefrigerador()
                                                        * r.getColumnaRefrigerador();
                                        int ocupados = ocupadas.size();
                                        dto.setCapacidadDisponible(totalEspacios - ocupados);

                                        return dto;
                                })
                                .collect(Collectors.toList());

                return ResponseEntity.ok(dtos);
        }

        /**
         * Crear atención completa (atención + contenedores + ubicaciones)
         * POST /api/movil/doctor/atenciones/completa
         */
        @PostMapping("/atenciones/completa")
        public ResponseEntity<?> crearAtencionCompleta(
                        @RequestBody CrearAtencionCompletaRequest request) {

                try {
                        // 1. Validaciones
                        Reserva reserva = reservaService.findById(request.getIdReserva());
                        if (reserva == null) {
                                return ResponseEntity.badRequest()
                                                .body(Map.of("error", "Reserva no encontrada"));
                        }

                        if (!"EN RESERVA".equals(reserva.getEstado())) {
                                return ResponseEntity.badRequest()
                                                .body(Map.of("error", "La reserva no está en estado EN RESERVA"));
                        }

                        // Validar que no exista ya una atención para esta reserva
                        List<Atencion> todasAtenciones = atencionService.findAll();
                        boolean existeAtencion = todasAtenciones.stream()
                                        .anyMatch(a -> a.getReserva() != null &&
                                                        a.getReserva().getId().equals(request.getIdReserva()));

                        if (existeAtencion) {
                                return ResponseEntity.badRequest()
                                                .body(Map.of("error", "Ya existe una atención para esta reserva"));
                        }

                        // Validar ubicaciones antes de crear nada
                        List<Ubicacion_Contenedor> todasUbicaciones = ubicacionContenedorService.findAll();
                        for (CrearAtencionCompletaRequest.ContenedorDTO contDto : request.getContenedores()) {
                                boolean ocupada = todasUbicaciones.stream()
                                                .anyMatch(u -> u.getRefrigerador() != null &&
                                                                u.getRefrigerador().getIdRefrigerador()
                                                                                .equals(contDto.getIdRefrigerador())
                                                                &&
                                                                u.getPisoRefrigerador().equals(contDto.getPiso()) &&
                                                                u.getFilaRefrigerador().equals(contDto.getFila()) &&
                                                                u.getColumnaRefrigerador()
                                                                                .equals(contDto.getColumna()));

                                if (ocupada) {
                                        return ResponseEntity.badRequest()
                                                        .body(Map.of("error",
                                                                        "La ubicación Piso:" + contDto.getPiso() +
                                                                                        " Fila:" + contDto.getFila() +
                                                                                        " Columna:"
                                                                                        + contDto.getColumna() +
                                                                                        " ya está ocupada"));
                                }
                        }

                        // 2. Crear atención (ahora en método transaccional separado)
                        AtencionCompletaResponse response = crearAtencionTransaccional(request);

                        return ResponseEntity.ok(response);

                } catch (Exception e) {
                        e.printStackTrace();
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                        .body(Map.of("error", e.getMessage()));
                }
        }

        @org.springframework.transaction.annotation.Transactional
        private AtencionCompletaResponse crearAtencionTransaccional(
                        CrearAtencionCompletaRequest request) {

                // 1. Recargar la reserva dentro del contexto transaccional
                Reserva reserva = reservaService.findById(request.getIdReserva());

                // 2. Crear atención
                Atencion atencion = new Atencion();
                atencion.setReserva(reserva);
                atencion.setEmpleado(empleadoService.obtenerPorId(request.getIdEmpleado().intValue()));
                atencion.setFecha(LocalDate.now());
                atencion.setHora(LocalTime.now());

                // Guardar sin flush inmediato para evitar problemas de cascada
                atencion = atencionService.save(atencion);

                // 2. Crear contenedores y ubicaciones
                List<ContenedorLeche> contenedoresCreados = new ArrayList<>();

                for (CrearAtencionCompletaRequest.ContenedorDTO contDto : request.getContenedores()) {
                        // Crear contenedor
                        ContenedorLeche contenedor = new ContenedorLeche();
                        contenedor.setAtencion(atencion);
                        contenedor.setCantidadMililitros(contDto.getCantidadMl());
                        contenedor.setEstado("REFRIGERADA"); // Estado correcto al guardar
                        contenedor.setFechaHoraExtraccion(LocalDateTime.now());
                        contenedor.setFechaHoraCaducidad(LocalDateTime.now().plusDays(5));
                        contenedor = contenedorLecheService.save(contenedor);
                        contenedoresCreados.add(contenedor);

                        // Crear ubicación
                        Ubicacion_Contenedor ubicacion = new Ubicacion_Contenedor();
                        ubicacion.setContenedor(contenedor);
                        ubicacion.setRefrigerador(
                                        refrigeradorService.findById(contDto.getIdRefrigerador()));
                        ubicacion.setPisoRefrigerador(contDto.getPiso());
                        ubicacion.setFilaRefrigerador(contDto.getFila());
                        ubicacion.setColumnaRefrigerador(contDto.getColumna());
                        ubicacionContenedorService.save(ubicacion);
                }

                // 3. Cambiar estado de reserva a FINALIZADO
                reserva.setEstado("FINALIZADO");
                reservaService.save(reserva);

                // 4. Preparar respuesta
                AtencionCompletaResponse response = new AtencionCompletaResponse();
                response.setIdAtencion(atencion.getId());
                response.setIdReserva(reserva.getId());
                response.setCantidadContenedores(contenedoresCreados.size());
                response.setTotalMililitros(
                                contenedoresCreados.stream()
                                                .map(ContenedorLeche::getCantidadMililitros)
                                                .reduce(BigDecimal.ZERO, BigDecimal::add));
                response.setMensaje("Atención creada exitosamente");

                return response;
        }

        /**
         * Marcar contenedor como retirado
         * PATCH /api/movil/doctor/contenedores/{id}/retirar
         */
        @PatchMapping("/contenedores/{id}/retirar")
        public ResponseEntity<?> marcarComoRetirada(@PathVariable Long id) {
                try {
                        ContenedorLeche contenedor = contenedorLecheService.findById(id);
                        if (contenedor == null) {
                                return ResponseEntity.notFound().build();
                        }

                        contenedor.setEstado("RETIRADA");
                        contenedorLecheService.save(contenedor);

                        return ResponseEntity.ok(Map.of("mensaje", "Contenedor marcado como retirado"));
                } catch (Exception e) {
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                        .body(Map.of("error", e.getMessage()));
                }
        }

        /**
         * Obtener lista de solicitudes de retiro pendientes
         * GET /api/movil/doctor/solicitudes-retiro
         * 
         * Retorna solo contenedores con estado POR RETIRAR
         * Incluye información del paciente y ubicación del contenedor
         * 
         * @return Lista de SolicitudRetiroDTO ordenadas por fecha de extracción
         */
        @GetMapping("/solicitudes-retiro")
        @org.springframework.transaction.annotation.Transactional(readOnly = true)
        public ResponseEntity<List<SolicitudRetiroDTO>> obtenerSolicitudesRetiro() {
                try {
                        // 1. Obtener todos los contenedores POR RETIRAR
                        List<ContenedorLeche> contenedoresPorRetirar = contenedorLecheService.findAll()
                                        .stream()
                                        .filter(c -> "POR RETIRAR".equals(c.getEstado()))
                                        .collect(Collectors.toList());

                        // 2. Convertir a DTO con información del paciente
                        List<SolicitudRetiroDTO> solicitudes = new ArrayList<>();

                        for (ContenedorLeche contenedor : contenedoresPorRetirar) {
                                // Obtener información del paciente a través de Atencion → Reserva → Paciente
                                Atencion atencion = contenedor.getAtencion();
                                if (atencion != null && atencion.getReserva() != null) {
                                        Reserva reserva = atencion.getReserva();
                                        PersonaPaciente paciente = reserva.getPersonaPaciente();

                                        if (paciente != null) {
                                                // Construir nombre completo
                                                String nombreCompleto = paciente.getPrimerNombre() + " " +
                                                                paciente.getPrimerApellido();
                                                if (paciente.getSegundoNombre() != null) {
                                                        nombreCompleto = paciente.getPrimerNombre() + " " +
                                                                        paciente.getSegundoNombre() + " " +
                                                                        paciente.getPrimerApellido();
                                                }

                                                // Obtener ubicación del contenedor
                                                String ubicacion = obtenerUbicacionContenedor(contenedor.getId());

                                                SolicitudRetiroDTO dto = new SolicitudRetiroDTO(
                                                                contenedor.getId(),
                                                                contenedor.getCantidadMililitros(),
                                                                contenedor.getFechaHoraExtraccion(),
                                                                contenedor.getFechaHoraCaducidad(),
                                                                paciente.getId(),
                                                                nombreCompleto,
                                                                paciente.getCedula(),
                                                                ubicacion);
                                                solicitudes.add(dto);
                                        }
                                }
                        }

                        // 3. Ordenar por fecha de extracción (más antiguos primero)
                        solicitudes.sort(Comparator.comparing(SolicitudRetiroDTO::getFechaExtraccion));

                        return ResponseEntity.ok(solicitudes);

                } catch (Exception e) {
                        e.printStackTrace();
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                        .body(Collections.emptyList());
                }
        }

        /**
         * Método auxiliar para obtener ubicación del contenedor
         * 
         * @param idContenedor ID del contenedor
         * @return String con formato "Refrigerador X - PY FZ CW" o "Sin ubicación"
         */
        private String obtenerUbicacionContenedor(Long idContenedor) {
                try {
                        List<Ubicacion_Contenedor> ubicaciones = ubicacionContenedorService.findAll();

                        for (Ubicacion_Contenedor ub : ubicaciones) {
                                if (ub.getContenedor() != null &&
                                                ub.getContenedor().getId().equals(idContenedor)) {
                                        Refrigerador refri = ub.getRefrigerador();
                                        if (refri != null) {
                                                return String.format("Refrigerador %d - P%d F%d C%d",
                                                                refri.getIdRefrigerador(),
                                                                ub.getPisoRefrigerador(),
                                                                ub.getFilaRefrigerador(),
                                                                ub.getColumnaRefrigerador());
                                        }
                                }
                        }
                } catch (Exception e) {
                        e.printStackTrace();
                }
                return "Sin ubicación";
        }

        @Autowired
        private ContenedorScheduledTask contenedorScheduledTask;

        @GetMapping("/test/ejecutar-caducidad")
        public ResponseEntity<?> testEjecutarCaducidad() {
                try {
                        contenedorScheduledTask.ejecutarManualmente();
                        return ResponseEntity.ok(Map.of(
                                        "mensaje", "Scheduled task ejecutado manualmente",
                                        "hora", LocalDateTime.now().toString()));
                } catch (Exception e) {
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                        .body(Map.of("error", e.getMessage()));
                }
        }

        /**
         * Endpoint para obtener estadísticas del doctor
         * Calcula métricas clínicas y operativas en un rango de fechas
         * 
         * @param idDoctor    ID del doctor
         * @param fechaInicio Fecha de inicio (opcional, por defecto hace 7 días)
         * @param fechaFin    Fecha de fin (opcional, por defecto hoy)
         * @return EstadisticasDoctorDTO con todas las métricas
         */
        @GetMapping("/estadisticas")
        public ResponseEntity<EstadisticasDoctorDTO> obtenerEstadisticas(
                        @RequestParam Integer idDoctor,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {

                try {
                        // Valores por defecto si no se proporcionan fechas
                        if (fechaInicio == null) {
                                fechaInicio = LocalDate.now().minusDays(7);
                        }
                        if (fechaFin == null) {
                                fechaFin = LocalDate.now();
                        }

                        // Validar que fechaInicio < fechaFin
                        if (fechaInicio.isAfter(fechaFin)) {
                                return ResponseEntity.badRequest().build();
                        }

                        EstadisticasDoctorDTO estadisticas = estadisticasDoctorService.calcularEstadisticas(
                                        idDoctor, fechaInicio, fechaFin);

                        return ResponseEntity.ok(estadisticas);

                } catch (Exception e) {
                        e.printStackTrace();
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
                }
        }
}
