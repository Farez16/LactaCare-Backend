package ista.M4A2.models.dto;

import ista.M4A2.models.entity.Institucion;

/**
 * DTO para Institución
 * El logo se maneja como String (Base64) tanto para enviar como para recibir
 */
public class InstitucionDTO {
    
    private Long idInstitucion;
    private String nombreInstitucion;
    private String logoInstitucion; // Base64 String

    // Constructor vacío
    public InstitucionDTO() {}

    /**
     * Constructor desde Entity
     * Como el logo ya es String en la entidad, simplemente lo asignamos
     */
    public InstitucionDTO(Institucion entity) {
        this.idInstitucion = entity.getIdInstitucion();
        this.nombreInstitucion = entity.getNombreInstitucion();
        this.logoInstitucion = entity.getLogoInstitucion(); // Ya es String
    }

    // Getters y Setters
    
    public Long getIdInstitucion() {
        return idInstitucion;
    }

    public void setIdInstitucion(Long idInstitucion) {
        this.idInstitucion = idInstitucion;
    }

    public String getNombreInstitucion() {
        return nombreInstitucion;
    }

    public void setNombreInstitucion(String nombreInstitucion) {
        this.nombreInstitucion = nombreInstitucion;
    }

    public String getLogoInstitucion() {
        return logoInstitucion;
    }

    public void setLogoInstitucion(String logoInstitucion) {
        this.logoInstitucion = logoInstitucion;
    }
}