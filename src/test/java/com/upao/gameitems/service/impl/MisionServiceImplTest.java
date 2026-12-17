package com.upao.gameitems.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.upao.gameitems.domain.entity.Jugador;
import com.upao.gameitems.domain.entity.Mision;
import com.upao.gameitems.domain.entity.ProgresoMision;
import com.upao.gameitems.dto.response.CompletarMisionResponse;
import com.upao.gameitems.exception.ConflictoException;
import com.upao.gameitems.exception.RecursoNoEncontradoException;
import com.upao.gameitems.repository.JugadorRepository;
import com.upao.gameitems.repository.MisionRepository;
import com.upao.gameitems.repository.ProgresoMisionRepository;
import com.upao.gameitems.service.JugadorService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class MisionServiceImplTest {

    private static final String WALLET = "0x70997970C51812dc3A010C7d01b50e0d17dc79C8";
    private static final long MISION_ID = 3;
    private static final long RECOMPENSA = 150;

    @Mock
    private MisionRepository misiones;
    @Mock
    private ProgresoMisionRepository progresos;
    @Mock
    private JugadorRepository jugadores;
    @Mock
    private JugadorService jugadorService;

    private MisionServiceImpl servicio;
    private Jugador jugador;
    private Mision mision;

    @BeforeEach
    void preparar() {
        servicio = new MisionServiceImpl(misiones, progresos, jugadores, jugadorService);
        jugador = new Jugador(WALLET.toLowerCase());
        mision = new Mision("La Cueva del Dragon", "desc", RECOMPENSA);
        ReflectionTestUtils.setField(mision, "id", MISION_ID);
    }

    @Test
    void completarSumaLasMonedasDeLaRecompensa() {
        when(misiones.findById(MISION_ID)).thenReturn(Optional.of(mision));
        when(jugadorService.buscarOCrearParaActualizar(WALLET)).thenReturn(jugador);
        when(progresos.existsByJugadorAndMision(jugador, mision)).thenReturn(false);

        CompletarMisionResponse respuesta = servicio.completar(MISION_ID, WALLET);

        assertThat(respuesta.monedasGanadas()).isEqualTo(RECOMPENSA);
        assertThat(respuesta.monedasTotales()).isEqualTo(RECOMPENSA);
        verify(progresos).save(any(ProgresoMision.class));
    }

    @Test
    void noSePuedeCompletarDosVecesLaMismaMision() {
        when(misiones.findById(MISION_ID)).thenReturn(Optional.of(mision));
        when(jugadorService.buscarOCrearParaActualizar(WALLET)).thenReturn(jugador);
        when(progresos.existsByJugadorAndMision(jugador, mision)).thenReturn(true);

        assertThatThrownBy(() -> servicio.completar(MISION_ID, WALLET)).isInstanceOf(ConflictoException.class);
        assertThat(jugador.getMonedas()).isZero();
    }

    @Test
    void rechazaUnaMisionInexistente() {
        when(misiones.findById(MISION_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.completar(MISION_ID, WALLET)).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
