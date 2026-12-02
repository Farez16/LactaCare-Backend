package ista.M4A2.servicios;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ista.M4A2.models.dao.IReservaDao;
import ista.M4A2.models.dao.Sala_LactanciaDao;
import ista.M4A2.models.dto.BloqueHorarioDTO;
import ista.M4A2.models.entity.HorariosSala;
import ista.M4A2.models.entity.Reserva;
import ista.M4A2.models.entity.Sala_Lactancia;
import ista.M4A2.models.services.impl.ReservaServiceImpl;

/** Reglas de negocio de las reservas: choques de horario y bloques disponibles. */
@ExtendWith(MockitoExtension.class)
class ReservaServiceImplTest {

    private static final LocalDate DIA = LocalDate.of(2026, 1, 15);

    @Mock
    private IReservaDao reservaDao;

    @Mock
    private Sala_LactanciaDao salaDao;

    @InjectMocks
    private ReservaServiceImpl servicio;

    @Test
    void rechazaUnaReservaQueSeCruzaConOtraEnLaMismaSala() {
        when(reservaDao.findBySalaLactanciaIdAndFecha(1L, DIA))
                .thenReturn(List.of(reserva(50L, "09:00", "09:30")));

        assertThatThrownBy(() -> servicio.save(reserva(null, "09:15", "09:45")))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("ocupada");
        verify(reservaDao, never()).save(any());
    }

    @Test
    void aceptaUnaReservaQueEmpiezaJustoCuandoTerminaLaAnterior() {
        when(reservaDao.findBySalaLactanciaIdAndFecha(1L, DIA))
                .thenReturn(List.of(reserva(50L, "09:00", "09:30")));
        when(reservaDao.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));

        Reserva guardada = servicio.save(reserva(null, "09:30", "10:00"));

        assertThat(guardada.getEstado()).isEqualTo("PENDIENTE");
    }

    @Test
    void alEditarUnaReservaNoChocaConsigoMisma() {
        Reserva existente = reserva(50L, "09:00", "09:30");
        when(reservaDao.findBySalaLactanciaIdAndFecha(1L, DIA)).thenReturn(List.of(existente));
        when(reservaDao.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));

        Reserva editada = reserva(50L, "09:00", "09:30");
        editada.setEstado("EN RESERVA");

        assertThat(servicio.save(editada).getEstado()).isEqualTo("EN RESERVA");
    }

    @Test
    void cancelarNoValidaHorarios() {
        when(reservaDao.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));
        Reserva cancelada = reserva(50L, "09:00", "09:30");
        cancelada.setEstado("CANCELADO");

        servicio.save(cancelada);

        verify(reservaDao, never()).findBySalaLactanciaIdAndFecha(any(), any());
    }

    @Test
    void generaBloquesDeTreintaMinutosYMarcaLosOcupados() {
        Sala_Lactancia sala = sala();
        HorariosSala horario = new HorariosSala();
        horario.setHoraApertura(LocalTime.of(8, 0));
        horario.setHoraCierre(LocalTime.of(10, 0));
        sala.setHorarioSala(horario);
        when(salaDao.findById(1L)).thenReturn(Optional.of(sala));
        when(reservaDao.findBySalaLactanciaIdAndFecha(1L, DIA))
                .thenReturn(List.of(reserva(50L, "08:30", "09:00")));

        List<BloqueHorarioDTO> bloques = servicio.obtenerHorariosDisponibles(1L, DIA);

        assertThat(bloques).hasSize(4);
        assertThat(bloques).extracting(BloqueHorarioDTO::isDisponible)
                .containsExactly(true, false, true, true);
    }

    @Test
    void salaInexistenteNoTieneBloques() {
        when(salaDao.findById(99L)).thenReturn(Optional.empty());

        assertThat(servicio.obtenerHorariosDisponibles(99L, DIA)).isEmpty();
        verifyNoInteractions(reservaDao);
    }

    private static Sala_Lactancia sala() {
        Sala_Lactancia sala = new Sala_Lactancia();
        sala.setIdLactario(1L);
        return sala;
    }

    private static Reserva reserva(Long id, String inicio, String fin) {
        Reserva r = new Reserva();
        r.setId(id);
        r.setFecha(DIA);
        r.setHoraInicio(LocalTime.parse(inicio));
        r.setHoraFin(LocalTime.parse(fin));
        r.setSalaLactancia(sala());
        return r;
    }
}
