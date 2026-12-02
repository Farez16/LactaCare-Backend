package ista.M4A2.MOVIL;

import java.io.Serializable;
import java.math.BigDecimal;

public class AtencionCompletaResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long idAtencion;
    private Long idReserva;
    private int cantidadContenedores;
    private BigDecimal totalMililitros;
    private String mensaje;

    public AtencionCompletaResponse() {
    }

    public Long getIdAtencion() {
        return idAtencion;
    }

    public void setIdAtencion(Long idAtencion) {
        this.idAtencion = idAtencion;
    }

    public Long getIdReserva() {
        return idReserva;
    }

    public void setIdReserva(Long idReserva) {
        this.idReserva = idReserva;
    }

    public int getCantidadContenedores() {
        return cantidadContenedores;
    }

    public void setCantidadContenedores(int cantidadContenedores) {
        this.cantidadContenedores = cantidadContenedores;
    }

    public BigDecimal getTotalMililitros() {
        return totalMililitros;
    }

    public void setTotalMililitros(BigDecimal totalMililitros) {
        this.totalMililitros = totalMililitros;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
