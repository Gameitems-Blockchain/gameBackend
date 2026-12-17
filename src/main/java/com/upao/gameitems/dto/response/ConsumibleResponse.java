package com.upao.gameitems.dto.response;

import com.upao.gameitems.domain.enums.TipoProducto;

public record ConsumibleResponse(long productoId, String nombre, TipoProducto tipo, int cantidad) {
}
