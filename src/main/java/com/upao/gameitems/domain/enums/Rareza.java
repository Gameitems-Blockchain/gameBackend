package com.upao.gameitems.domain.enums;

import java.util.Arrays;

public enum Rareza {
    ESPECIAL(1, "Especial"),
    EPICA(2, "Épica"),
    LEGENDARIA(3, "Legendaria");

    private final long valorContrato;
    private final String etiqueta;

    Rareza(long valorContrato, String etiqueta) {
        this.valorContrato = valorContrato;
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static String etiquetaDe(long valorContrato) {
        return Arrays.stream(values())
                .filter(r -> r.valorContrato == valorContrato)
                .map(Rareza::getEtiqueta)
                .findFirst()
                .orElse("Desconocida");
    }
}
