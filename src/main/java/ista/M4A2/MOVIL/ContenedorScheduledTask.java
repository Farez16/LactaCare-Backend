package ista.M4A2.MOVIL;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import ista.M4A2.models.entity.ContenedorLeche;
import ista.M4A2.models.services.serv.IContenedorLecheService;

/**
 * Tarea programada para actualizar automáticamente el estado de contenedores
 * caducados
 * Se ejecuta cada hora para verificar y actualizar contenedores cuya fecha de
 * caducidad ha pasado
 * 
 * Estados afectados:
 * - REFRIGERADA → CADUCADA (si fecha caducidad < ahora)
 * - POR RETIRAR → CADUCADA (si fecha caducidad < ahora)
 * 
 * Estados NO afectados:
 * - RETIRADA (estado final, no cambia)
 * - CADUCADA (ya está caducado)
 */
@Component
public class ContenedorScheduledTask {

    @Autowired
    private IContenedorLecheService contenedorLecheService;

    /**
     * Actualiza contenedores caducados a estado CADUCADA
     * 
     * Cron: "0 0 * * * *"
     * - Segundo: 0
     * - Minuto: 0
     * - Hora: * (cada hora)
     * - Día del mes: *
     * - Mes: *
     * - Día de la semana: *
     * 
     * Ejecución: 00:00, 01:00, 02:00, ..., 23:00
     */
    @Scheduled(cron = "0 0 * * * *")
    public void actualizarContenedoresCaducados() {
        LocalDateTime ahora = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        try {
            // Obtener todos los contenedores
            List<ContenedorLeche> contenedores = contenedorLecheService.findAll();

            int actualizados = 0;
            int yaCaducados = 0;
            int sinFecha = 0;
            int retirados = 0;

            for (ContenedorLeche contenedor : contenedores) {
                String estadoActual = contenedor.getEstado();
                LocalDateTime fechaCaducidad = contenedor.getFechaHoraCaducidad();

                // Validar que tenga fecha de caducidad
                if (fechaCaducidad == null) {
                    sinFecha++;
                    continue;
                }

                // Si ya está caducado, solo contar
                if ("CADUCADA".equals(estadoActual)) {
                    yaCaducados++;
                    continue;
                }

                // Si está retirado, no cambiar (estado final)
                if ("RETIRADA".equals(estadoActual)) {
                    retirados++;
                    continue;
                }

                // Verificar si la fecha de caducidad ya pasó
                if (fechaCaducidad.isBefore(ahora)) {
                    contenedor.setEstado("CADUCADA");
                    contenedorLecheService.save(contenedor);
                    actualizados++;

                    System.out.println(String.format(
                            "[CADUCIDAD] Contenedor ID %d actualizado a CADUCADA (estado anterior: %s, caducó: %s)",
                            contenedor.getId(),
                            estadoActual,
                            fechaCaducidad.format(formatter)));
                }
            }

            // Log resumen solo si hay actividad relevante
            if (actualizados > 0 || yaCaducados > 0 || sinFecha > 0) {
                System.out.println(String.format(
                        "[CADUCIDAD] Resumen - Actualizados: %d | Ya caducados: %d | Retirados: %d | Sin fecha: %d | Total: %d | Hora: %s",
                        actualizados, yaCaducados, retirados, sinFecha, contenedores.size(), ahora.format(formatter)));
            }

        } catch (Exception e) {
            System.err.println("[CADUCIDAD] Error al actualizar contenedores: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Método de prueba para ejecutar manualmente (opcional)
     * Útil para testing sin esperar la hora programada
     * 
     * Puede ser llamado desde un endpoint de testing o desde consola
     */
    public void ejecutarManualmente() {
        System.out.println("[CADUCIDAD] Ejecución manual iniciada");
        actualizarContenedoresCaducados();
    }
}
