package com.upao.gameitems.mapper;

import com.upao.gameitems.domain.entity.InventarioConsumible;
import com.upao.gameitems.domain.entity.Jugador;
import com.upao.gameitems.dto.response.ConsumibleResponse;
import com.upao.gameitems.dto.response.JugadorResponse;

public final class JugadorMapper {

    private JugadorMapper() {
    }

    public static JugadorResponse aRespuesta(Jugador jugador) {
        return new JugadorResponse(jugador.getWallet(), jugador.getMonedas());
    }

    public static ConsumibleResponse aRespuesta(InventarioConsumible consumible) {
        return new ConsumibleResponse(
                consumible.getProducto().getId(),
                consumible.getProducto().getNombre(),
                consumible.getProducto().getTipo(),
                consumible.getCantidad());
    }
}
