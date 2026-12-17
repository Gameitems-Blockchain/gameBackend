package com.upao.gameitems.dto.response;

public record MisionResponse(
        long id, String titulo, String descripcion, long recompensaMonedas, boolean completada) {
}
