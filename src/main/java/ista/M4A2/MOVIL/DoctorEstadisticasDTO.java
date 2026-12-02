package ista.M4A2.MOVIL;

import java.io.Serializable;

public class DoctorEstadisticasDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int citasHoy;
    private int pendientes;
    private int atenciones;
    private int solicitudesRetiro;
    private DoctorReservaDTO proximaReserva;

    public DoctorEstadisticasDTO() {
    }

    public DoctorEstadisticasDTO(int citasHoy, int pendientes, int atenciones,
            int solicitudesRetiro, DoctorReservaDTO proximaReserva) {
        this.citasHoy = citasHoy;
        this.pendientes = pendientes;
        this.atenciones = atenciones;
        this.solicitudesRetiro = solicitudesRetiro;
        this.proximaReserva = proximaReserva;
    }

    public int getCitasHoy() {
        return citasHoy;
    }

    public void setCitasHoy(int citasHoy) {
        this.citasHoy = citasHoy;
    }

    public int getPendientes() {
        return pendientes;
    }

    public void setPendientes(int pendientes) {
        this.pendientes = pendientes;
    }

    public int getAtenciones() {
        return atenciones;
    }

    public void setAtenciones(int atenciones) {
        this.atenciones = atenciones;
    }

    public int getSolicitudesRetiro() {
        return solicitudesRetiro;
    }

    public void setSolicitudesRetiro(int solicitudesRetiro) {
        this.solicitudesRetiro = solicitudesRetiro;
    }

    public DoctorReservaDTO getProximaReserva() {
        return proximaReserva;
    }

    public void setProximaReserva(DoctorReservaDTO proximaReserva) {
        this.proximaReserva = proximaReserva;
    }
}
