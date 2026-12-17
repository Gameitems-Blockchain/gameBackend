package com.upao.gameitems.dto.response;

import com.upao.gameitems.domain.enums.TipoProducto;

public record ProductoResponse(
        long id, String nombre, String descripcion, TipoProducto tipo, long precioMonedas) {
}
