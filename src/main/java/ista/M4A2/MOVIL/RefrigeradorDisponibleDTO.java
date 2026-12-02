package ista.M4A2.MOVIL;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class RefrigeradorDisponibleDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String nombre;
    private int pisos;
    private int filas;
    private int columnas;
    private int capacidadDisponible;
    private List<UbicacionOcupadaDTO> ubicacionesOcupadas;

    public RefrigeradorDisponibleDTO() {
        this.ubicacionesOcupadas = new ArrayList<>();
    }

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

    public int getPisos() {
        return pisos;
    }

    public void setPisos(int pisos) {
        this.pisos = pisos;
    }

    public int getFilas() {
        return filas;
    }

    public void setFilas(int filas) {
        this.filas = filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public void setColumnas(int columnas) {
        this.columnas = columnas;
    }

    public int getCapacidadDisponible() {
        return capacidadDisponible;
    }

    public void setCapacidadDisponible(int capacidadDisponible) {
        this.capacidadDisponible = capacidadDisponible;
    }

    public List<UbicacionOcupadaDTO> getUbicacionesOcupadas() {
        return ubicacionesOcupadas;
    }

    public void setUbicacionesOcupadas(List<UbicacionOcupadaDTO> ubicacionesOcupadas) {
        this.ubicacionesOcupadas = ubicacionesOcupadas;
    }
}
