package com.upao.gameitems.repository;

import com.upao.gameitems.domain.entity.InventarioConsumible;
import com.upao.gameitems.domain.entity.Jugador;
import com.upao.gameitems.domain.entity.ProductoTienda;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InventarioConsumibleRepository extends JpaRepository<InventarioConsumible, Long> {

    List<InventarioConsumible> findByJugador(Jugador jugador);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from InventarioConsumible i where i.jugador = :jugador and i.producto = :producto")
    Optional<InventarioConsumible> buscarParaActualizar(
            @Param("jugador") Jugador jugador, @Param("producto") ProductoTienda producto);
}
