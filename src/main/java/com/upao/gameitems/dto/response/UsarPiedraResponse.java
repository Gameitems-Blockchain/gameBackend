package com.upao.gameitems.dto.response;

public record UsarPiedraResponse(
        long idItem, long nivelAnterior, long nivelNuevo, String hashTransaccion, int piedrasRestantes) {
}
