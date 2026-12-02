package ista.M4A2.models.dto;

import java.time.LocalTime;

public class BloqueHorarioDTO {
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private boolean disponible;

    // Constructor vacío
    public BloqueHorarioDTO() {
    }

    // Constructor con parámetros
    public BloqueHorarioDTO(LocalTime horaInicio, LocalTime horaFin, boolean disponible) {
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.disponible = disponible;
    }

    // Getters y Setters
    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(LocalTime horaFin) {
        this.horaFin = horaFin;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }
}
