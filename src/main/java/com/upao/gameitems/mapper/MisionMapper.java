package com.upao.gameitems.mapper;

import com.upao.gameitems.domain.entity.Mision;
import com.upao.gameitems.dto.response.MisionResponse;

public final class MisionMapper {

    private MisionMapper() {
    }

    public static MisionResponse aRespuesta(Mision mision, boolean completada) {
        return new MisionResponse(
                mision.getId(), mision.getTitulo(), mision.getDescripcion(), mision.getRecompensaMonedas(), completada);
    }
}
