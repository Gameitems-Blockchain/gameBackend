package com.upao.gameitems.service.impl;

import com.upao.gameitems.domain.entity.Jugador;
import com.upao.gameitems.domain.entity.Mision;
import com.upao.gameitems.domain.entity.ProgresoMision;
import com.upao.gameitems.dto.response.CompletarMisionResponse;
import com.upao.gameitems.dto.response.MisionResponse;
import com.upao.gameitems.exception.ConflictoException;
import com.upao.gameitems.exception.RecursoNoEncontradoException;
import com.upao.gameitems.mapper.MisionMapper;
import com.upao.gameitems.repository.JugadorRepository;
import com.upao.gameitems.repository.MisionRepository;
import com.upao.gameitems.repository.ProgresoMisionRepository;
import com.upao.gameitems.service.JugadorService;
import com.upao.gameitems.service.MisionService;
import com.upao.gameitems.util.Wallets;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MisionServiceImpl implements MisionService {

    private final MisionRepository misiones;
    private final ProgresoMisionRepository progresos;
    private final JugadorRepository jugadores;
    private final JugadorService jugadorService;

    public MisionServiceImpl(
            MisionRepository misiones,
            ProgresoMisionRepository progresos,
            JugadorRepository jugadores,
            JugadorService jugadorService) {
        this.misiones = misiones;
        this.progresos = progresos;
        this.jugadores = jugadores;
        this.jugadorService = jugadorService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MisionResponse> listar(String wallet) {
        Set<Long> completadas = wallet == null
                ? Set.of()
                : jugadores.findByWallet(Wallets.normalizar(wallet))
                        .map(progresos::idsMisionesCompletadas)
                        .orElse(Set.of());
        return misiones.findAll().stream()
                .map(mision -> MisionMapper.aRespuesta(mision, completadas.contains(mision.getId())))
                .toList();
    }

    @Override
    @Transactional
    public CompletarMisionResponse completar(long misionId, String wallet) {
        Mision mision = misiones.findById(misionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("La mision " + misionId + " no existe"));
        Jugador jugador = jugadorService.buscarOCrearParaActualizar(wallet);
        if (progresos.existsByJugadorAndMision(jugador, mision)) {
            throw new ConflictoException("Ya completaste la mision \"" + mision.getTitulo() + "\"");
        }
        progresos.save(new ProgresoMision(jugador, mision));
        jugador.sumarMonedas(mision.getRecompensaMonedas());
        return new CompletarMisionResponse(mision.getId(), mision.getRecompensaMonedas(), jugador.getMonedas());
    }
}
