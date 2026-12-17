package com.upao.gameitems.service.impl;

import com.upao.gameitems.blockchain.GameItemsGateway;
import com.upao.gameitems.blockchain.ItemOnChain;
import com.upao.gameitems.config.PropiedadesApp;
import com.upao.gameitems.domain.entity.InventarioConsumible;
import com.upao.gameitems.domain.entity.Jugador;
import com.upao.gameitems.domain.entity.ProductoTienda;
import com.upao.gameitems.domain.enums.TipoProducto;
import com.upao.gameitems.dto.response.UsarPiedraResponse;
import com.upao.gameitems.exception.AccesoDenegadoException;
import com.upao.gameitems.exception.ConflictoException;
import com.upao.gameitems.exception.RecursoNoEncontradoException;
import com.upao.gameitems.repository.InventarioConsumibleRepository;
import com.upao.gameitems.repository.ProductoTiendaRepository;
import com.upao.gameitems.service.ItemService;
import com.upao.gameitems.service.JugadorService;
import com.upao.gameitems.util.Wallets;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ItemServiceImpl implements ItemService {

    private static final int PIEDRAS_POR_USO = 1;

    private final GameItemsGateway gateway;
    private final JugadorService jugadorService;
    private final ProductoTiendaRepository productos;
    private final InventarioConsumibleRepository consumibles;
    private final PropiedadesApp propiedades;

    public ItemServiceImpl(
            GameItemsGateway gateway,
            JugadorService jugadorService,
            ProductoTiendaRepository productos,
            InventarioConsumibleRepository consumibles,
            PropiedadesApp propiedades) {
        this.gateway = gateway;
        this.jugadorService = jugadorService;
        this.productos = productos;
        this.consumibles = consumibles;
        this.propiedades = propiedades;
    }

    @Override
    @Transactional
    public UsarPiedraResponse usarPiedra(long idItem, String wallet) {
        String walletNormalizada = Wallets.normalizar(wallet);
        ItemOnChain item = gateway.item(idItem)
                .orElseThrow(() -> new RecursoNoEncontradoException("El item " + idItem + " no existe"));
        if (!gateway.propietarioDe(idItem).equalsIgnoreCase(walletNormalizada)) {
            throw new AccesoDenegadoException("El item " + idItem + " no pertenece a la wallet indicada");
        }

        long nivelMaximo = gateway.nivelMaximo();
        if (item.nivel() >= nivelMaximo) {
            throw new ConflictoException("El item ya esta en el nivel maximo (" + nivelMaximo + ")");
        }

        Jugador jugador = jugadorService.buscarOCrear(walletNormalizada);
        ProductoTienda piedra = productos.findFirstByTipo(TipoProducto.PIEDRA_MORADA)
                .orElseThrow(() -> new IllegalStateException("La tienda no tiene configurada la piedra morada"));
        InventarioConsumible inventario = consumibles.buscarParaActualizar(jugador, piedra)
                .filter(i -> i.getCantidad() >= PIEDRAS_POR_USO)
                .orElseThrow(() -> new ConflictoException("No tienes piedras moradas. Compra una en la tienda"));

        long nuevoNivel = Math.min(item.nivel() + propiedades.juego().nivelesPorPiedra(), nivelMaximo);
        String hash = gateway.subirNivel(idItem, nuevoNivel);

        inventario.consumir(PIEDRAS_POR_USO);
        return new UsarPiedraResponse(idItem, item.nivel(), nuevoNivel, hash, inventario.getCantidad());
    }
}
