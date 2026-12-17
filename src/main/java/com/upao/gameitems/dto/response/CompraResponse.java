package com.upao.gameitems.dto.response;

public record CompraResponse(
        long productoId, int cantidad, long monedasGastadas, long monedasRestantes, int cantidadEnInventario) {
}
