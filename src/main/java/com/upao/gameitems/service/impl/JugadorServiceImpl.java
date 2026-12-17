package com.upao.gameitems.service.impl;

import com.upao.gameitems.blockchain.GameItemsGateway;
import com.upao.gameitems.domain.entity.Jugador;
import com.upao.gameitems.dto.response.ConsumibleResponse;
import com.upao.gameitems.dto.response.InventarioResponse;
import com.upao.gameitems.dto.response.ItemResponse;
import com.upao.gameitems.dto.response.JugadorResponse;
import com.upao.gameitems.mapper.ItemMapper;
import com.upao.gameitems.mapper.JugadorMapper;
import com.upao.gameitems.repository.InventarioConsumibleRepository;
import com.upao.gameitems.repository.JugadorRepository;
import com.upao.gameitems.service.JugadorService;
import com.upao.gameitems.util.Wallets;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JugadorServiceImpl implements JugadorService {

    private final JugadorRepository jugadores;
    private final InventarioConsumibleRepository consumibles;
    private final GameItemsGateway gateway;

    public JugadorServiceImpl(
            JugadorRepository jugadores, InventarioConsumibleRepository consumibles, GameItemsGateway gateway) {
        this.jugadores = jugadores;
        this.consumibles = consumibles;
        this.gateway = gateway;
    }

    @Override
    @Transactional
    public JugadorResponse obtener(String wallet) {
        return JugadorMapper.aRespuesta(buscarOCrear(wallet));
    }

    @Override
    @Transactional
    public InventarioResponse inventario(String wallet) {
        Jugador jugador = buscarOCrear(wallet);
        List<ItemResponse> items = gateway.itemsDe(jugador.getWallet()).stream().map(ItemMapper::aRespuesta).toList();
        List<ConsumibleResponse> piedras = consumibles.findByJugador(jugador).stream()
                .filter(consumible -> consumible.getCantidad() > 0)
                .map(JugadorMapper::aRespuesta)
                .toList();
        return new InventarioResponse(jugador.getWallet(), jugador.getMonedas(), items, piedras);
    }

    @Override
    @Transactional
    public Jugador buscarOCrear(String wallet) {
        String normalizada = Wallets.normalizar(wallet);
        return jugadores.findByWallet(normalizada).orElseGet(() -> jugadores.save(new Jugador(normalizada)));
    }

    @Override
    @Transactional
    public Jugador buscarOCrearParaActualizar(String wallet) {
        String normalizada = Wallets.normalizar(wallet);
        return jugadores.buscarParaActualizar(normalizada).orElseGet(() -> jugadores.save(new Jugador(normalizada)));
    }
}
