package com.upao.gameitems.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "inventario_consumible",
        uniqueConstraints = @UniqueConstraint(columnNames = {"jugador_id", "producto_id"}))
public class InventarioConsumible {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jugador_id")
    private Jugador jugador;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "producto_id")
    private ProductoTienda producto;

    @Column(nullable = false)
    private int cantidad;

    protected InventarioConsumible() {
    }

    public InventarioConsumible(Jugador jugador, ProductoTienda producto) {
        this.jugador = jugador;
        this.producto = producto;
    }

    public ProductoTienda getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void agregar(int unidades) {
        this.cantidad += unidades;
    }

    public void consumir(int unidades) {
        this.cantidad -= unidades;
    }
}
