package com.upao.gameitems.mapper;

import com.upao.gameitems.domain.entity.ProductoTienda;
import com.upao.gameitems.dto.response.ProductoResponse;

public final class ProductoMapper {

    private ProductoMapper() {
    }

    public static ProductoResponse aRespuesta(ProductoTienda producto) {
        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getTipo(),
                producto.getPrecioMonedas());
    }
}
