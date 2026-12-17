package com.upao.gameitems.util;

import java.util.Locale;

public final class Wallets {

    private Wallets() {
    }

    public static String normalizar(String wallet) {
        return wallet.toLowerCase(Locale.ROOT);
    }
}
