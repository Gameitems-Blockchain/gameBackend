package com.upao.gameitems.domain.entity;

import com.upao.gameitems.domain.enums.EstadoMision;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

@Entity
@Table(name = "progreso_mision",
        uniqueConstraints = @UniqueConstraint(columnNames = {"jugador_id", "mision_id"}))
public class ProgresoMision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jugador_id")
    private Jugador jugador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mision_id")
    private Mision mision;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoMision estado;

    @Column(nullable = false)
    private Instant completadaEn;

    protected ProgresoMision() {
    }

    public ProgresoMision(Jugador jugador, Mision mision) {
        this.jugador = jugador;
        this.mision = mision;
        this.estado = EstadoMision.COMPLETADA;
        this.completadaEn = Instant.now();
    }
}
