package ista.M4A2.MOVIL;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para solicitudes de retiro de contenedores
 * Incluye información del contenedor y del paciente solicitante
 * 
 * Usado en: GET /api/movil/doctor/solicitudes-retiro
 */
public class SolicitudRetiroDTO {

    private Long idContenedor;
    private BigDecimal cantidadMl;
    private LocalDateTime fechaExtraccion;
    private LocalDateTime fechaCaducidad;
    private Long idPaciente;
    private String nombrePaciente;
    private String cedulaPaciente;
    private String ubicacion;

    // Constructor vacío
    public SolicitudRetiroDTO() {
    }

    // Constructor completo
    public SolicitudRetiroDTO(Long idContenedor, BigDecimal cantidadMl,
            LocalDateTime fechaExtraccion, LocalDateTime fechaCaducidad,
            Long idPaciente, String nombrePaciente,
            String cedulaPaciente, String ubicacion) {
        this.idContenedor = idContenedor;
        this.cantidadMl = cantidadMl;
        this.fechaExtraccion = fechaExtraccion;
        this.fechaCaducidad = fechaCaducidad;
        this.idPaciente = idPaciente;
        this.nombrePaciente = nombrePaciente;
        this.cedulaPaciente = cedulaPaciente;
        this.ubicacion = ubicacion;
    }

    // Getters y Setters
    public Long getIdContenedor() {
        return idContenedor;
    }

    public void setIdContenedor(Long idContenedor) {
        this.idContenedor = idContenedor;
    }

    public BigDecimal getCantidadMl() {
        return cantidadMl;
    }

    public void setCantidadMl(BigDecimal cantidadMl) {
        this.cantidadMl = cantidadMl;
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

    public Long getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(Long idPaciente) {
        this.idPaciente = idPaciente;
    }

    public String getNombrePaciente() {
        return nombrePaciente;
    }

    public void setNombrePaciente(String nombrePaciente) {
        this.nombrePaciente = nombrePaciente;
    }

    public String getCedulaPaciente() {
        return cedulaPaciente;
    }

    public void setCedulaPaciente(String cedulaPaciente) {
        this.cedulaPaciente = cedulaPaciente;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }
}
