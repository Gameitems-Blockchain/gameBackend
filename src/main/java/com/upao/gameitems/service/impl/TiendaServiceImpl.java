package com.upao.gameitems.service.impl;

import com.upao.gameitems.domain.entity.InventarioConsumible;
import com.upao.gameitems.domain.entity.Jugador;
import com.upao.gameitems.domain.entity.ProductoTienda;
import com.upao.gameitems.dto.request.ComprarRequest;
import com.upao.gameitems.dto.response.CompraResponse;
import com.upao.gameitems.dto.response.ProductoResponse;
import com.upao.gameitems.exception.ConflictoException;
import com.upao.gameitems.exception.RecursoNoEncontradoException;
import com.upao.gameitems.mapper.ProductoMapper;
import com.upao.gameitems.repository.InventarioConsumibleRepository;
import com.upao.gameitems.repository.ProductoTiendaRepository;
import com.upao.gameitems.service.JugadorService;
import com.upao.gameitems.service.TiendaService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TiendaServiceImpl implements TiendaService {

    private final ProductoTiendaRepository productos;
    private final InventarioConsumibleRepository consumibles;
    private final JugadorService jugadorService;

    public TiendaServiceImpl(
            ProductoTiendaRepository productos,
            InventarioConsumibleRepository consumibles,
            JugadorService jugadorService) {
        this.productos = productos;
        this.consumibles = consumibles;
        this.jugadorService = jugadorService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> productos() {
        return productos.findAll().stream().map(ProductoMapper::aRespuesta).toList();
    }

    @Override
    @Transactional
    public CompraResponse comprar(ComprarRequest solicitud) {
        ProductoTienda producto = productos.findById(solicitud.productoId()).orElseThrow(
                () -> new RecursoNoEncontradoException("El producto " + solicitud.productoId() + " no existe"));
        Jugador jugador = jugadorService.buscarOCrearParaActualizar(solicitud.wallet());

        int cantidad = solicitud.cantidad();
        long costo = producto.getPrecioMonedas() * cantidad;
        if (jugador.getMonedas() < costo) {
            throw new ConflictoException(
                    "Monedas insuficientes: necesitas " + costo + " y tienes " + jugador.getMonedas());
        }

        jugador.restarMonedas(costo);
        InventarioConsumible inventario = consumibles.buscarParaActualizar(jugador, producto)
                .orElseGet(() -> new InventarioConsumible(jugador, producto));
        inventario.agregar(cantidad);
        consumibles.save(inventario);

        return new CompraResponse(producto.getId(), cantidad, costo, jugador.getMonedas(), inventario.getCantidad());
    }
}
