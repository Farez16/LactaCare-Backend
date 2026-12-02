package ista.M4A2.models.dao;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import ista.M4A2.models.entity.SistemaAlerta;

public interface SistemaAlertaDao extends CrudRepository<SistemaAlerta, Long>{

	List<SistemaAlerta> findByTipoAlerta(String tipoAlerta);

	// Obtiene números IOT distintos que NO tienen refrigerador asignado
    @Query("SELECT DISTINCT sa.numeroIOT FROM SistemaAlerta sa " +
           "WHERE sa.refrigerador IS NULL AND sa.numeroIOT IS NOT NULL " +
           "ORDER BY sa.numeroIOT")
    List<String> findNumerosIOTDisponibles();
    
    // Método alternativo: obtener TODOS los números IOT únicos (por si quieres mostrar todos)
    @Query("SELECT DISTINCT sa.numeroIOT FROM SistemaAlerta sa " +
           "WHERE sa.numeroIOT IS NOT NULL ORDER BY sa.numeroIOT")
    List<String> findAllNumerosIOTUnicos();
	
}
