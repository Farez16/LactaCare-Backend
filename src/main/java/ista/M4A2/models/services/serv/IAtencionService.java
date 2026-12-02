package ista.M4A2.models.services.serv;

import java.time.LocalDate;
import java.util.List;

import ista.M4A2.models.entity.Atencion;

public interface IAtencionService {

	public List<Atencion> findAll();

	public Atencion save(Atencion atencion);

	public Atencion findById(Long id);

	public void delete(Long id);

	/**
	 * Obtiene atenciones del doctor con contenedores cargados
	 * Optimizado para estadísticas - usa JOIN FETCH
	 */
	List<Atencion> findByEmpleadoAndFechaBetweenWithContenedores(
			Integer idEmpleado,
			LocalDate fechaInicio,
			LocalDate fechaFin);
}
