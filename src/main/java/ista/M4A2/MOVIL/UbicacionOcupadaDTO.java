package ista.M4A2.MOVIL;

import java.io.Serializable;

/**
 * DTO para representar ubicaciones ocupadas en un refrigerador
 */
public class UbicacionOcupadaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer piso;
    private Integer fila;
    private Integer columna;

    public UbicacionOcupadaDTO() {
    }

    public UbicacionOcupadaDTO(Integer piso, Integer fila, Integer columna) {
        this.piso = piso;
        this.fila = fila;
        this.columna = columna;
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

    @Override
    public String toString() {
        return "UbicacionOcupadaDTO{" +
                "piso=" + piso +
                ", fila=" + fila +
                ", columna=" + columna +
                '}';
    }
}
