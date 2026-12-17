package com.upao.gameitems.dto.response;

import java.util.List;

public record InventarioResponse(
        String wallet, long monedas, List<ItemResponse> items, List<ConsumibleResponse> consumibles) {
}
