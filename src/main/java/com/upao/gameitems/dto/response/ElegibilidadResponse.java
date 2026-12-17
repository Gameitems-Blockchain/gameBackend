package com.upao.gameitems.dto.response;

public record ElegibilidadResponse(
        long idItem, String wallet, boolean elegible, String motivo, long nivelMinimo) {
}
