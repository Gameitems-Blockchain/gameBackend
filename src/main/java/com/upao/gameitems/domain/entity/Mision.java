package com.upao.gameitems.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "mision")
public class Mision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String titulo;

    @Column(nullable = false)
    private String descripcion;

    @Column(nullable = false)
    private long recompensaMonedas;

    protected Mision() {
    }

    public Mision(String titulo, String descripcion, long recompensaMonedas) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.recompensaMonedas = recompensaMonedas;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public long getRecompensaMonedas() {
        return recompensaMonedas;
    }
}
