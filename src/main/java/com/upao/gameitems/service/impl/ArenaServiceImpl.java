package com.upao.gameitems.service.impl;

import com.upao.gameitems.blockchain.ElegibilidadArena;
import com.upao.gameitems.blockchain.GameItemsGateway;
import com.upao.gameitems.dto.response.ElegibilidadResponse;
import com.upao.gameitems.service.ArenaService;
import com.upao.gameitems.util.Wallets;
import org.springframework.stereotype.Service;

@Service
public class ArenaServiceImpl implements ArenaService {

    private final GameItemsGateway gateway;

    public ArenaServiceImpl(GameItemsGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public ElegibilidadResponse elegibilidad(long idItem, String wallet) {
        String walletNormalizada = Wallets.normalizar(wallet);
        ElegibilidadArena resultado = gateway.elegibilidadArena(walletNormalizada, idItem);
        return new ElegibilidadResponse(
                idItem, walletNormalizada, resultado.elegible(), resultado.motivo(), resultado.nivelMinimo());
    }
}
