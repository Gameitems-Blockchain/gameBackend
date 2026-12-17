package com.upao.gameitems.service;

import com.upao.gameitems.domain.entity.Jugador;
import com.upao.gameitems.dto.response.InventarioResponse;
import com.upao.gameitems.dto.response.JugadorResponse;

public interface JugadorService {

    JugadorResponse obtener(String wallet);

    InventarioResponse inventario(String wallet);

    Jugador buscarOCrear(String wallet);

    Jugador buscarOCrearParaActualizar(String wallet);
}
