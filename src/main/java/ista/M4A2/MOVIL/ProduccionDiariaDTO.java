package ista.M4A2.MOVIL;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO para representar la producción diaria de leche materna
 * Usado en reportes y estadísticas del módulo Doctor
 */
public class ProduccionDiariaDTO {

    @JsonProperty("fecha")
    private String fecha; // Formato: yyyy-MM-dd

    @JsonProperty("cantidadLitros")
    private Double cantidadLitros;

    @JsonProperty("numeroContenedores")
    private Long numeroContenedores;

    // Constructor vacío
    public ProduccionDiariaDTO() {
    }

    // Constructor completo
    public ProduccionDiariaDTO(String fecha, Double cantidadLitros, Long numeroContenedores) {
        this.fecha = fecha;
        this.cantidadLitros = cantidadLitros;
        this.numeroContenedores = numeroContenedores;
    }

    // Getters y Setters
    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public Double getCantidadLitros() {
        return cantidadLitros;
    }

    public void setCantidadLitros(Double cantidadLitros) {
        this.cantidadLitros = cantidadLitros;
    }

    public Long getNumeroContenedores() {
        return numeroContenedores;
    }

    public void setNumeroContenedores(Long numeroContenedores) {
        this.numeroContenedores = numeroContenedores;
    }
}
