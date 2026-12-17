package com.upao.gameitems.blockchain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.util.StringUtils;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DespliegueContratos(
        String red,
        long chainId,
        String gameItems,
        String arenaExterna,
        String intercambiosVentas) {

    public DespliegueContratos conDirecciones(String gameItemsNuevo, String arenaNueva) {
        return new DespliegueContratos(
                red,
                chainId,
                StringUtils.hasText(gameItemsNuevo) ? gameItemsNuevo : gameItems,
                StringUtils.hasText(arenaNueva) ? arenaNueva : arenaExterna,
                intercambiosVentas);
    }
}
