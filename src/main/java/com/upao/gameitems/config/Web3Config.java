package com.upao.gameitems.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.upao.gameitems.blockchain.DespliegueContratos;
import com.upao.gameitems.exception.BlockchainException;
import java.io.IOException;
import java.io.InputStream;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StringUtils;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;

@Configuration
public class Web3Config {

    private static final String CARPETA_DESPLIEGUES = "blockchain/";

    @Bean
    public Web3j web3j(PropiedadesApp propiedades) {
        return Web3j.build(new HttpService(propiedades.blockchain().rpcUrl()));
    }

    @Bean
    @Lazy
    public Credentials cuentaJuego(PropiedadesApp propiedades) {
        String clave = propiedades.blockchain().gameAccountPrivateKey();
        if (!StringUtils.hasText(clave)) {
            throw new BlockchainException(
                    "Falta la clave de la Cuenta del juego: define la variable de entorno GAME_ACCOUNT_PRIVATE_KEY");
        }
        return Credentials.create(clave);
    }

    @Bean
    @Lazy
    public DespliegueContratos despliegue(PropiedadesApp propiedades, ObjectMapper mapeadorJson) {
        PropiedadesApp.Blockchain config = propiedades.blockchain();
        String archivo = CARPETA_DESPLIEGUES + config.red() + ".json";
        ClassPathResource recurso = new ClassPathResource(archivo);
        if (!recurso.exists()) {
            throw new BlockchainException("No existe " + archivo
                    + ". Despliega los contratos desde gameContracts para generarlo");
        }
        try (InputStream entrada = recurso.getInputStream()) {
            DespliegueContratos leido = mapeadorJson.readValue(entrada, DespliegueContratos.class);
            return leido.conDirecciones(config.contractAddress(), config.arenaAddress());
        } catch (IOException e) {
            throw new BlockchainException("No se pudo leer " + archivo, e);
        }
    }
}
