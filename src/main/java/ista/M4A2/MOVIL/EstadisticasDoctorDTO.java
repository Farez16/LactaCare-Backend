package ista.M4A2.MOVIL;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

/**
 * DTO para estadísticas del Doctor
 * Contiene métricas clínicas y operativas para reportes
 */
public class EstadisticasDoctorDTO {

    @JsonProperty("totalAtenciones")
    private Long totalAtenciones;

    @JsonProperty("totalLecheLitros")
    private Double totalLecheLitros;

    @JsonProperty("totalPacientes")
    private Long totalPacientes;

    @JsonProperty("totalContenedores")
    private Long totalContenedores;

    @JsonProperty("solicitudesPendientes")
    private Long solicitudesPendientes;

    @JsonProperty("contenedoresPorEstado")
    private Map<String, Long> contenedoresPorEstado;

    @JsonProperty("produccionSemanal")
    private List<ProduccionDiariaDTO> produccionSemanal;

    @JsonProperty("tasaCumplimiento")
    private Double tasaCumplimiento;

    // Constructor vacío
    public EstadisticasDoctorDTO() {
    }

    // Constructor completo
    public EstadisticasDoctorDTO(Long totalAtenciones, Double totalLecheLitros, Long totalPacientes,
            Long totalContenedores, Long solicitudesPendientes,
            Map<String, Long> contenedoresPorEstado,
            List<ProduccionDiariaDTO> produccionSemanal,
            Double tasaCumplimiento) {
        this.totalAtenciones = totalAtenciones;
        this.totalLecheLitros = totalLecheLitros;
        this.totalPacientes = totalPacientes;
        this.totalContenedores = totalContenedores;
        this.solicitudesPendientes = solicitudesPendientes;
        this.contenedoresPorEstado = contenedoresPorEstado;
        this.produccionSemanal = produccionSemanal;
        this.tasaCumplimiento = tasaCumplimiento;
    }

    // Getters y Setters
    public Long getTotalAtenciones() {
        return totalAtenciones;
    }

    public void setTotalAtenciones(Long totalAtenciones) {
        this.totalAtenciones = totalAtenciones;
    }

    public Double getTotalLecheLitros() {
        return totalLecheLitros;
    }

    public void setTotalLecheLitros(Double totalLecheLitros) {
        this.totalLecheLitros = totalLecheLitros;
    }

    public Long getTotalPacientes() {
        return totalPacientes;
    }

    public void setTotalPacientes(Long totalPacientes) {
        this.totalPacientes = totalPacientes;
    }

    public Long getTotalContenedores() {
        return totalContenedores;
    }

    public void setTotalContenedores(Long totalContenedores) {
        this.totalContenedores = totalContenedores;
    }

    public Long getSolicitudesPendientes() {
        return solicitudesPendientes;
    }

    public void setSolicitudesPendientes(Long solicitudesPendientes) {
        this.solicitudesPendientes = solicitudesPendientes;
    }

    public Map<String, Long> getContenedoresPorEstado() {
        return contenedoresPorEstado;
    }

    public void setContenedoresPorEstado(Map<String, Long> contenedoresPorEstado) {
        this.contenedoresPorEstado = contenedoresPorEstado;
    }

    public List<ProduccionDiariaDTO> getProduccionSemanal() {
        return produccionSemanal;
    }

    public void setProduccionSemanal(List<ProduccionDiariaDTO> produccionSemanal) {
        this.produccionSemanal = produccionSemanal;
    }

    public Double getTasaCumplimiento() {
        return tasaCumplimiento;
    }

    public void setTasaCumplimiento(Double tasaCumplimiento) {
        this.tasaCumplimiento = tasaCumplimiento;
    }
}
