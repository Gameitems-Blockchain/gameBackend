package com.upao.gameitems.blockchain;

import java.util.List;
import java.util.Optional;

public interface GameItemsGateway {

    List<ItemOnChain> itemsDe(String wallet);

    Optional<ItemOnChain> item(long idItem);

    String propietarioDe(long idItem);

    long nivelMaximo();

    String subirNivel(long idItem, long nuevoNivel);

    ElegibilidadArena elegibilidadArena(String wallet, long idItem);
}
