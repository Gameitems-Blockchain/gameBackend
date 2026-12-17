package com.upao.gameitems.service;

import com.upao.gameitems.dto.response.ElegibilidadResponse;

public interface ArenaService {

    ElegibilidadResponse elegibilidad(long idItem, String wallet);
}
