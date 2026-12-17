package com.upao.gameitems.repository;

import com.upao.gameitems.domain.entity.ProductoTienda;
import com.upao.gameitems.domain.enums.TipoProducto;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoTiendaRepository extends JpaRepository<ProductoTienda, Long> {

    Optional<ProductoTienda> findFirstByTipo(TipoProducto tipo);
}
