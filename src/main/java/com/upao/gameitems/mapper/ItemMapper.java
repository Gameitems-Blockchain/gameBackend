package com.upao.gameitems.mapper;

import com.upao.gameitems.blockchain.ItemOnChain;
import com.upao.gameitems.domain.enums.Rareza;
import com.upao.gameitems.dto.response.ItemResponse;

public final class ItemMapper {

    private ItemMapper() {
    }

    public static ItemResponse aRespuesta(ItemOnChain item) {
        return new ItemResponse(
                item.id(), item.nombre(), item.tipo(), item.rareza(), Rareza.etiquetaDe(item.rareza()), item.nivel());
    }
}
