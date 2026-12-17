package com.upao.gameitems.repository;

import com.upao.gameitems.domain.entity.Jugador;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JugadorRepository extends JpaRepository<Jugador, Long> {

    Optional<Jugador> findByWallet(String wallet);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select j from Jugador j where j.wallet = :wallet")
    Optional<Jugador> buscarParaActualizar(@Param("wallet") String wallet);
}
