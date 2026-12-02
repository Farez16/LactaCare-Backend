package ista.M4A2.servicios;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ista.M4A2.MOVIL.ContenedorScheduledTask;
import ista.M4A2.models.entity.ContenedorLeche;
import ista.M4A2.models.services.serv.IContenedorLecheService;

/** Tarea programada que marca como CADUCADA la leche vencida. */
@ExtendWith(MockitoExtension.class)
class ContenedorScheduledTaskTest {

    @Mock
    private IContenedorLecheService contenedorService;

    @InjectMocks
    private ContenedorScheduledTask tarea;

    @Test
    void marcaComoCaducadosSoloLosVencidosQueSiguenGuardados() {
        LocalDateTime ayer = LocalDateTime.now().minusDays(1);
        LocalDateTime manana = LocalDateTime.now().plusDays(1);

        ContenedorLeche refrigeradaVencida = contenedor(1L, "REFRIGERADA", ayer);
        ContenedorLeche porRetirarVencida = contenedor(2L, "POR RETIRAR", ayer);
        ContenedorLeche refrigeradaVigente = contenedor(3L, "REFRIGERADA", manana);
        ContenedorLeche retiradaVencida = contenedor(4L, "RETIRADA", ayer);
        ContenedorLeche sinFecha = contenedor(5L, "REFRIGERADA", null);

        when(contenedorService.findAll()).thenReturn(List.of(
                refrigeradaVencida, porRetirarVencida, refrigeradaVigente, retiradaVencida, sinFecha));

        tarea.actualizarContenedoresCaducados();

        assertThat(refrigeradaVencida.getEstado()).isEqualTo("CADUCADA");
        assertThat(porRetirarVencida.getEstado()).isEqualTo("CADUCADA");
        assertThat(refrigeradaVigente.getEstado()).isEqualTo("REFRIGERADA");
        assertThat(retiradaVencida.getEstado()).isEqualTo("RETIRADA");
        assertThat(sinFecha.getEstado()).isEqualTo("REFRIGERADA");
        verify(contenedorService, times(2)).save(any());
    }

    private static ContenedorLeche contenedor(Long id, String estado, LocalDateTime caducidad) {
        ContenedorLeche c = new ContenedorLeche();
        c.setId(id);
        c.setEstado(estado);
        c.setFechaHoraCaducidad(caducidad);
        return c;
    }
}
