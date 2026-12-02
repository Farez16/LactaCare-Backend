package ista.M4A2.MOVIL;

/**
 * DTO simple para Cubículo
 * Evita problemas de LazyInitializationException
 */
public class CubiculoDTO {

    private Long id;
    private String nombre;
    private Boolean disponible;
    private Long idSalaLactancia;
    private String nombreSala;

    // Constructor vacío
    public CubiculoDTO() {
    }

    // Constructor completo
    public CubiculoDTO(Long id, String nombre, Boolean disponible, Long idSalaLactancia, String nombreSala) {
        this.id = id;
        this.nombre = nombre;
        this.disponible = disponible;
        this.idSalaLactancia = idSalaLactancia;
        this.nombreSala = nombreSala;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Boolean getDisponible() {
        return disponible;
    }

    public void setDisponible(Boolean disponible) {
        this.disponible = disponible;
    }

    public Long getIdSalaLactancia() {
        return idSalaLactancia;
    }

    public void setIdSalaLactancia(Long idSalaLactancia) {
        this.idSalaLactancia = idSalaLactancia;
    }

    public String getNombreSala() {
        return nombreSala;
    }

    public void setNombreSala(String nombreSala) {
        this.nombreSala = nombreSala;
    }
}
