package com.upao.gameitems.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "jugador")
public class Jugador {

    private static final int LONGITUD_WALLET = 42;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = LONGITUD_WALLET)
    private String wallet;

    @Column(nullable = false)
    private long monedas;

    @Column(nullable = false)
    private Instant creadoEn;

    protected Jugador() {
    }

    public Jugador(String wallet) {
        this.wallet = wallet;
        this.creadoEn = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getWallet() {
        return wallet;
    }

    public long getMonedas() {
        return monedas;
    }

    public void sumarMonedas(long cantidad) {
        this.monedas += cantidad;
    }

    public void restarMonedas(long cantidad) {
        this.monedas -= cantidad;
    }
}
