package com.upao.gameitems.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "gameitems")
public record PropiedadesApp(Cors cors, Blockchain blockchain, Juego juego) {

    public record Cors(String origenPermitido) {
    }

    public record Blockchain(
            String rpcUrl,
            String red,
            String gameAccountPrivateKey,
            String contractAddress,
            String arenaAddress) {
    }

    public record Juego(int nivelesPorPiedra) {
    }
}
