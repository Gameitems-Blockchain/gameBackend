package com.upao.gameitems.repository;

import com.upao.gameitems.domain.entity.Jugador;
import com.upao.gameitems.domain.entity.Mision;
import com.upao.gameitems.domain.entity.ProgresoMision;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProgresoMisionRepository extends JpaRepository<ProgresoMision, Long> {

    boolean existsByJugadorAndMision(Jugador jugador, Mision mision);

    @Query("select p.mision.id from ProgresoMision p where p.jugador = :jugador")
    Set<Long> idsMisionesCompletadas(@Param("jugador") Jugador jugador);
}
