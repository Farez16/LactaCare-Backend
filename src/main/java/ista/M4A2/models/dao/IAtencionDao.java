package ista.M4A2.models.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ista.M4A2.models.entity.Atencion;

import java.time.LocalDate;
import java.util.List;

public interface IAtencionDao extends JpaRepository<Atencion, Long> {

    /**
     * Query optimizada para estadísticas del doctor
     * Usa JOIN FETCH para cargar contenedores en una sola query
     * Filtra directamente en SQL por empleado y rango de fechas
     */
    @Query("SELECT DISTINCT a FROM Atencion a " +
            "LEFT JOIN FETCH a.contenedoresLeche " +
            "LEFT JOIN FETCH a.reserva " +
            "WHERE a.empleado.idPerEmpleado = :idEmpleado " +
            "AND a.fecha BETWEEN :fechaInicio AND :fechaFin")
    List<Atencion> findByEmpleadoAndFechaBetweenWithContenedores(
            @Param("idEmpleado") Integer idEmpleado,
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin") LocalDate fechaFin);
}
