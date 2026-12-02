package ista.M4A2.services;

import ista.M4A2.MOVIL.EstadisticasDoctorDTO;
import ista.M4A2.MOVIL.ProduccionDiariaDTO;
import ista.M4A2.models.entity.Atencion;
import ista.M4A2.models.entity.ContenedorLeche;
import ista.M4A2.models.entity.PersonaPaciente;
import ista.M4A2.models.entity.Reserva;
import ista.M4A2.models.services.serv.IAtencionService;
import ista.M4A2.models.services.serv.IContenedorLecheService;
import ista.M4A2.models.services.serv.IReservaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio para calcular estadísticas del Doctor
 * Genera métricas clínicas y operativas para reportes
 */
@Service
public class EstadisticasDoctorService {

        @Autowired
        private IAtencionService atencionService;

        @Autowired
        private IContenedorLecheService contenedorLecheService;

        /**
         * Calcula estadísticas del doctor en un rango de fechas
         * 
         * @param idDoctor    ID del doctor (Integer)
         * @param fechaInicio Fecha de inicio del rango
         * @param fechaFin    Fecha de fin del rango
         * @return EstadisticasDoctorDTO con todas las métricas calculadas
         */
        @org.springframework.transaction.annotation.Transactional(readOnly = true)
        public EstadisticasDoctorDTO calcularEstadisticas(Integer idDoctor, LocalDate fechaInicio, LocalDate fechaFin) {

                // 1. Obtener atenciones del doctor con contenedores en una sola query
                // (optimizado)
                List<Atencion> atencionesFiltradas = atencionService
                                .findByEmpleadoAndFechaBetweenWithContenedores(idDoctor, fechaInicio, fechaFin);

                // 2. Obtener todos los contenedores (ya están cargados por JOIN FETCH)
                List<ContenedorLeche> contenedores = new ArrayList<>();
                for (Atencion atencion : atencionesFiltradas) {
                        if (atencion.getContenedoresLeche() != null) {
                                contenedores.addAll(atencion.getContenedoresLeche());
                        }
                }

                // 3. Calcular métricas
                Long totalAtenciones = (long) atencionesFiltradas.size();

                // Total de leche en litros
                Double totalLecheLitros = contenedores.stream()
                                .map(ContenedorLeche::getCantidadMililitros)
                                .filter(Objects::nonNull)
                                .mapToDouble(BigDecimal::doubleValue)
                                .sum() / 1000.0; // Convertir ml a litros

                // Pacientes únicos
                Set<PersonaPaciente> pacientesUnicos = atencionesFiltradas.stream()
                                .map(a -> a.getReserva())
                                .filter(Objects::nonNull)
                                .map(Reserva::getPersonaPaciente)
                                .filter(Objects::nonNull)
                                .collect(Collectors.toSet());
                Long totalPacientes = (long) pacientesUnicos.size();

                // Total de contenedores
                Long totalContenedores = (long) contenedores.size();

                // Solicitudes pendientes (contenedores en estado POR RETIRAR)
                Long solicitudesPendientes = contenedores.stream()
                                .filter(c -> "POR RETIRAR".equalsIgnoreCase(c.getEstado()))
                                .count();

                // Contenedores por estado
                Map<String, Long> contenedoresPorEstado = contenedores.stream()
                                .collect(Collectors.groupingBy(
                                                c -> c.getEstado() != null ? c.getEstado() : "DESCONOCIDO",
                                                Collectors.counting()));

                // Producción semanal (agrupar por día)
                List<ProduccionDiariaDTO> produccionSemanal = calcularProduccionSemanal(contenedores);

                // Tasa de cumplimiento simplificada (basada en atenciones completadas)
                // Asumimos que cada atención representa una reserva completada
                Double tasaCumplimiento = totalAtenciones > 0 ? 100.0 : 0.0;

                // 4. Construir DTO
                return new EstadisticasDoctorDTO(
                                totalAtenciones,
                                totalLecheLitros,
                                totalPacientes,
                                totalContenedores,
                                solicitudesPendientes,
                                contenedoresPorEstado,
                                produccionSemanal,
                                tasaCumplimiento);
        }

        /**
         * Calcula la producción diaria de leche agrupada por fecha
         */
        private List<ProduccionDiariaDTO> calcularProduccionSemanal(List<ContenedorLeche> contenedores) {
                Map<String, List<ContenedorLeche>> contenedoresPorFecha = contenedores.stream()
                                .filter(c -> c.getFechaHoraExtraccion() != null)
                                .collect(Collectors.groupingBy(c -> {
                                        LocalDate fecha = c.getFechaHoraExtraccion().toLocalDate();
                                        return fecha.format(DateTimeFormatter.ISO_LOCAL_DATE);
                                }));

                List<ProduccionDiariaDTO> produccion = new ArrayList<>();
                for (Map.Entry<String, List<ContenedorLeche>> entry : contenedoresPorFecha.entrySet()) {
                        String fecha = entry.getKey();
                        List<ContenedorLeche> contenedoresDia = entry.getValue();

                        Double cantidadLitros = contenedoresDia.stream()
                                        .map(ContenedorLeche::getCantidadMililitros)
                                        .filter(Objects::nonNull)
                                        .mapToDouble(BigDecimal::doubleValue)
                                        .sum() / 1000.0;

                        Long numeroContenedores = (long) contenedoresDia.size();

                        produccion.add(new ProduccionDiariaDTO(fecha, cantidadLitros, numeroContenedores));
                }

                // Ordenar por fecha
                produccion.sort(Comparator.comparing(ProduccionDiariaDTO::getFecha));

                return produccion;
        }

        /**
         * Verifica si una fecha está dentro del rango especificado
         */
        private boolean estaEnRango(LocalDate fecha, LocalDate inicio, LocalDate fin) {
                if (fecha == null)
                        return false;
                return !fecha.isBefore(inicio) && !fecha.isAfter(fin);
        }
}
