package com.upao.gameitems.exception;

public class BlockchainException extends RuntimeException {

    public BlockchainException(String mensaje) {
        super(mensaje);
    }

    public BlockchainException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
