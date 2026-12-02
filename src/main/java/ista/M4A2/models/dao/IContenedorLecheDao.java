package ista.M4A2.models.dao;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import ista.M4A2.models.entity.ContenedorLeche;

public interface IContenedorLecheDao extends CrudRepository<ContenedorLeche, Long>{

	/** Id de la paciente dueña del contenedor (contenedor -> atención -> reserva -> paciente). */
	@Query("SELECT c.atencion.reserva.personaPaciente.id FROM ContenedorLeche c WHERE c.id = :id")
	Long findIdPacienteByContenedor(@Param("id") Long idContenedor);
}
