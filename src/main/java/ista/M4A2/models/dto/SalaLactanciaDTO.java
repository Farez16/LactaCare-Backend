package ista.M4A2.models.dto;

import java.time.LocalTime;

public class SalaLactanciaDTO {
    private Long idLactario;
    private String nombreCMedico;
    private String direccionCMedico;
    private String correoCMedico;
    private String telefonoCMedico;
    private String latitudCMedico;
    private String longitudCMedico;
    private String estado;

    // Horario (aplanado)
    private LocalTime horaApertura;
    private LocalTime horaCierre;

    // Institución (aplanado)
    private String nombreInstitucion;

    // Constructores
    public SalaLactanciaDTO() {
    }

    // Getters y Setters
    public Long getIdLactario() {
        return idLactario;
    }

    public void setIdLactario(Long idLactario) {
        this.idLactario = idLactario;
    }

    public String getNombreCMedico() {
        return nombreCMedico;
    }

    public void setNombreCMedico(String nombreCMedico) {
        this.nombreCMedico = nombreCMedico;
    }

    public String getDireccionCMedico() {
        return direccionCMedico;
    }

    public void setDireccionCMedico(String direccionCMedico) {
        this.direccionCMedico = direccionCMedico;
    }

    public String getCorreoCMedico() {
        return correoCMedico;
    }

    public void setCorreoCMedico(String correoCMedico) {
        this.correoCMedico = correoCMedico;
    }

    public String getTelefonoCMedico() {
        return telefonoCMedico;
    }

    public void setTelefonoCMedico(String telefonoCMedico) {
        this.telefonoCMedico = telefonoCMedico;
    }

    public String getLatitudCMedico() {
        return latitudCMedico;
    }

    public void setLatitudCMedico(String latitudCMedico) {
        this.latitudCMedico = latitudCMedico;
    }

    public String getLongitudCMedico() {
        return longitudCMedico;
    }

    public void setLongitudCMedico(String longitudCMedico) {
        this.longitudCMedico = longitudCMedico;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalTime getHoraApertura() {
        return horaApertura;
    }

    public void setHoraApertura(LocalTime horaApertura) {
        this.horaApertura = horaApertura;
    }

    public LocalTime getHoraCierre() {
        return horaCierre;
    }

    public void setHoraCierre(LocalTime horaCierre) {
        this.horaCierre = horaCierre;
    }

    public String getNombreInstitucion() {
        return nombreInstitucion;
    }

    public void setNombreInstitucion(String nombreInstitucion) {
        this.nombreInstitucion = nombreInstitucion;
    }
}
