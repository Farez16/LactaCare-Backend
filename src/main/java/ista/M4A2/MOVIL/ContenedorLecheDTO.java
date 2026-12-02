package ista.M4A2.MOVIL;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO para ContenedorLeche específico para la app móvil
 * Cumple con REQUERIMIENTOS.md Sección 3.E
 * 
 * Incluye campos necesarios para:
 * - Visualización en tarjetas (cantidad, estado)
 * - Filtros (estado: Todo, Caducada, Refrigerada, Congelada, Retirada)
 * - Validación de caducidad (fechaCaducidad)
 * - Acción de retirar (solo Refrigerada y Congelada)
 */
public class ContenedorLecheDTO {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("estado")
    private String estado;

    @JsonProperty("cantidadMl")
    private BigDecimal cantidad;

    @JsonProperty("fechaExtraccion")
    private LocalDateTime fechaExtraccion;

    @JsonProperty("fechaCaducidad")
    private LocalDateTime fechaCaducidad;

    // Constructor vacío
    public ContenedorLecheDTO() {
    }

    // Constructor completo
    public ContenedorLecheDTO(Long id, String estado, BigDecimal cantidad,
            LocalDateTime fechaExtraccion, LocalDateTime fechaCaducidad) {
        this.id = id;
        this.estado = estado;
        this.cantidad = cantidad;
        this.fechaExtraccion = fechaExtraccion;
        this.fechaCaducidad = fechaCaducidad;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public void setCantidad(BigDecimal cantidad) {
        this.cantidad = cantidad;
    }

    public LocalDateTime getFechaExtraccion() {
        return fechaExtraccion;
    }

    public void setFechaExtraccion(LocalDateTime fechaExtraccion) {
        this.fechaExtraccion = fechaExtraccion;
    }

    public LocalDateTime getFechaCaducidad() {
        return fechaCaducidad;
    }

    public void setFechaCaducidad(LocalDateTime fechaCaducidad) {
        this.fechaCaducidad = fechaCaducidad;
    }
}
