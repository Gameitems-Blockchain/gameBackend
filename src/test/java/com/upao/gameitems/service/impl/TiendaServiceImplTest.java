package com.upao.gameitems.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.upao.gameitems.domain.entity.Jugador;
import com.upao.gameitems.domain.entity.ProductoTienda;
import com.upao.gameitems.domain.enums.TipoProducto;
import com.upao.gameitems.dto.request.ComprarRequest;
import com.upao.gameitems.dto.response.CompraResponse;
import com.upao.gameitems.exception.ConflictoException;
import com.upao.gameitems.exception.RecursoNoEncontradoException;
import com.upao.gameitems.repository.InventarioConsumibleRepository;
import com.upao.gameitems.repository.ProductoTiendaRepository;
import com.upao.gameitems.service.JugadorService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class TiendaServiceImplTest {

    private static final String WALLET = "0x70997970C51812dc3A010C7d01b50e0d17dc79C8";
    private static final long PRODUCTO_ID = 1;
    private static final long PRECIO = 100;

    @Mock
    private ProductoTiendaRepository productos;
    @Mock
    private InventarioConsumibleRepository consumibles;
    @Mock
    private JugadorService jugadorService;

    private TiendaServiceImpl servicio;
    private Jugador jugador;
    private ProductoTienda piedra;

    @BeforeEach
    void preparar() {
        servicio = new TiendaServiceImpl(productos, consumibles, jugadorService);
        jugador = new Jugador(WALLET.toLowerCase());
        piedra = new ProductoTienda("Piedra morada", "desc", TipoProducto.PIEDRA_MORADA, PRECIO);
        ReflectionTestUtils.setField(piedra, "id", PRODUCTO_ID);
    }

    @Test
    void compraDescuentaMonedasYAgregaAlInventario() {
        jugador.sumarMonedas(250);
        when(productos.findById(PRODUCTO_ID)).thenReturn(Optional.of(piedra));
        when(jugadorService.buscarOCrearParaActualizar(WALLET)).thenReturn(jugador);
        when(consumibles.buscarParaActualizar(jugador, piedra)).thenReturn(Optional.empty());

        CompraResponse respuesta = servicio.comprar(new ComprarRequest(WALLET, PRODUCTO_ID, 2));

        assertThat(respuesta.monedasGastadas()).isEqualTo(2 * PRECIO);
        assertThat(respuesta.monedasRestantes()).isEqualTo(50);
        assertThat(respuesta.cantidadEnInventario()).isEqualTo(2);
        assertThat(jugador.getMonedas()).isEqualTo(50);
    }

    @Test
    void rechazaSiNoAlcanzanLasMonedas() {
        jugador.sumarMonedas(PRECIO - 1);
        when(productos.findById(PRODUCTO_ID)).thenReturn(Optional.of(piedra));
        when(jugadorService.buscarOCrearParaActualizar(WALLET)).thenReturn(jugador);

        assertThatThrownBy(() -> servicio.comprar(new ComprarRequest(WALLET, PRODUCTO_ID, 1)))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("Monedas insuficientes");
        assertThat(jugador.getMonedas()).isEqualTo(PRECIO - 1);
    }

    @Test
    void rechazaSiElProductoNoExiste() {
        when(productos.findById(PRODUCTO_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.comprar(new ComprarRequest(WALLET, PRODUCTO_ID, 1)))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }
}
