package ista.M4A2.MOVIL;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

public class CrearAtencionCompletaRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long idReserva;
    private Long idEmpleado;
    private List<ContenedorDTO> contenedores;

    public CrearAtencionCompletaRequest() {
    }

    public Long getIdReserva() {
        return idReserva;
    }

    public void setIdReserva(Long idReserva) {
        this.idReserva = idReserva;
    }

    public Long getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(Long idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public List<ContenedorDTO> getContenedores() {
        return contenedores;
    }

    public void setContenedores(List<ContenedorDTO> contenedores) {
        this.contenedores = contenedores;
    }

    // Clase interna para los contenedores
    public static class ContenedorDTO implements Serializable {

        private static final long serialVersionUID = 1L;

        private BigDecimal cantidadMl;
        private Long idRefrigerador;
        private Integer piso;
        private Integer fila;
        private Integer columna;

        public ContenedorDTO() {
        }

        public BigDecimal getCantidadMl() {
            return cantidadMl;
        }

        public void setCantidadMl(BigDecimal cantidadMl) {
            this.cantidadMl = cantidadMl;
        }

        public Long getIdRefrigerador() {
            return idRefrigerador;
        }

        public void setIdRefrigerador(Long idRefrigerador) {
            this.idRefrigerador = idRefrigerador;
        }

        public Integer getPiso() {
            return piso;
        }

        public void setPiso(Integer piso) {
            this.piso = piso;
        }

        public Integer getFila() {
            return fila;
        }

        public void setFila(Integer fila) {
            this.fila = fila;
        }

        public Integer getColumna() {
            return columna;
        }

        public void setColumna(Integer columna) {
            this.columna = columna;
        }
    }
}
