package ista.M4A2.models.entity;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "sistema_alertas")
public class SistemaAlerta implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "numero_IOT", length = 5, unique = true)
    private String numeroIOT;
    
    @OneToOne
    @JoinColumn(name = "id_refrigerador", nullable = true, unique = true)
    private Refrigerador refrigerador;
    
    @Column(name = "tipo_alerta", length = 10)
    private String tipoAlerta;
    
    @Column(name = "temperatura_alerta", length = 5)
    private float temperaturaAlerta;
    
    @Column(name = "fecha_hora_alerta")
    private LocalDateTime fechaHoraAlerta;
    
    public SistemaAlerta() {
    }
    
    public SistemaAlerta(Long id, String numeroIOT, String tipoAlerta, float temperaturaAlerta,
            LocalDateTime fechaHoraAlerta) {
        super();
        this.id = id;
        this.numeroIOT = numeroIOT;
        this.tipoAlerta = tipoAlerta;
        this.temperaturaAlerta = temperaturaAlerta;
        this.fechaHoraAlerta = fechaHoraAlerta;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNumeroIOT() {
        return numeroIOT;
    }
    
    public void setNumeroIOT(String numeroIOT) {
        this.numeroIOT = numeroIOT;
    }
    
    public Refrigerador getRefrigerador() {
        return refrigerador;
    }
    
    public void setRefrigerador(Refrigerador refrigerador) {
        this.refrigerador = refrigerador;
    }
    
    public String getTipoAlerta() {
        return tipoAlerta;
    }
    
    public void setTipoAlerta(String tipoAlerta) {
        this.tipoAlerta = tipoAlerta;
    }
    
    public float getTemperaturaAlerta() {
        return temperaturaAlerta;
    }
    
    public void setTemperaturaAlerta(float temperaturaAlerta) {
        this.temperaturaAlerta = temperaturaAlerta;
    }
    
    public LocalDateTime getFechaHoraAlerta() {
        return fechaHoraAlerta;
    }
    
    public void setFechaHoraAlerta(LocalDateTime fechaHoraAlerta) {
        this.fechaHoraAlerta = fechaHoraAlerta;
    }
}