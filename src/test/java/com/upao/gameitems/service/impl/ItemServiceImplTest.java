package com.upao.gameitems.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.upao.gameitems.blockchain.GameItemsGateway;
import com.upao.gameitems.blockchain.ItemOnChain;
import com.upao.gameitems.config.PropiedadesApp;
import com.upao.gameitems.domain.entity.InventarioConsumible;
import com.upao.gameitems.domain.entity.Jugador;
import com.upao.gameitems.domain.entity.ProductoTienda;
import com.upao.gameitems.domain.enums.TipoProducto;
import com.upao.gameitems.dto.response.UsarPiedraResponse;
import com.upao.gameitems.exception.AccesoDenegadoException;
import com.upao.gameitems.exception.BlockchainException;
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

@ExtendWith(MockitoExtension.class)
class ItemServiceImplTest {

    private static final String WALLET = "0x70997970C51812dc3A010C7d01b50e0d17dc79C8";
    private static final String OTRA_WALLET = "0x3C44CdDdB6a900fa2b585dd299e03d12FA4293BC";
    private static final long ID_ITEM = 7;
    private static final long NIVEL_MAXIMO = 50;
    private static final String HASH = "0xabc123";

    @Mock
    private GameItemsGateway gateway;
    @Mock
    private JugadorService jugadorService;
    @Mock
    private ProductoTiendaRepository productos;
    @Mock
    private InventarioConsumibleRepository consumibles;

    private ItemServiceImpl servicio;
    private Jugador jugador;
    private ProductoTienda piedra;

    @BeforeEach
    void preparar() {
        PropiedadesApp propiedades = new PropiedadesApp(null, null, new PropiedadesApp.Juego(5));
        servicio = new ItemServiceImpl(gateway, jugadorService, productos, consumibles, propiedades);
        jugador = new Jugador(WALLET.toLowerCase());
        piedra = new ProductoTienda("Piedra morada", "desc", TipoProducto.PIEDRA_MORADA, 100);
    }

    private void itemEnCadena(long nivel, String propietario) {
        when(gateway.item(ID_ITEM)).thenReturn(Optional.of(new ItemOnChain(ID_ITEM, "Espada", "Espada", 3, nivel)));
        when(gateway.propietarioDe(ID_ITEM)).thenReturn(propietario);
        lenient().when(gateway.nivelMaximo()).thenReturn(NIVEL_MAXIMO);
    }

    private InventarioConsumible conPiedras(int cantidad) {
        when(jugadorService.buscarOCrear(WALLET.toLowerCase())).thenReturn(jugador);
        when(productos.findFirstByTipo(TipoProducto.PIEDRA_MORADA)).thenReturn(Optional.of(piedra));
        InventarioConsumible inventario = new InventarioConsumible(jugador, piedra);
        inventario.agregar(cantidad);
        when(consumibles.buscarParaActualizar(jugador, piedra)).thenReturn(Optional.of(inventario));
        return inventario;
    }

    @Test
    void subeCincoNivelesYConsumeUnaPiedra() {
        itemEnCadena(10, WALLET);
        InventarioConsumible inventario = conPiedras(2);
        when(gateway.subirNivel(ID_ITEM, 15)).thenReturn(HASH);

        UsarPiedraResponse respuesta = servicio.usarPiedra(ID_ITEM, WALLET);

        assertThat(respuesta.nivelAnterior()).isEqualTo(10);
        assertThat(respuesta.nivelNuevo()).isEqualTo(15);
        assertThat(respuesta.hashTransaccion()).isEqualTo(HASH);
        assertThat(respuesta.piedrasRestantes()).isEqualTo(1);
        assertThat(inventario.getCantidad()).isEqualTo(1);
    }

    @Test
    void noPasaDelNivelMaximo() {
        itemEnCadena(48, WALLET);
        conPiedras(1);
        when(gateway.subirNivel(ID_ITEM, NIVEL_MAXIMO)).thenReturn(HASH);

        assertThat(servicio.usarPiedra(ID_ITEM, WALLET).nivelNuevo()).isEqualTo(NIVEL_MAXIMO);
    }

    @Test
    void rechazaSiElItemNoExiste() {
        when(gateway.item(ID_ITEM)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.usarPiedra(ID_ITEM, WALLET)).isInstanceOf(RecursoNoEncontradoException.class);
        verify(gateway, never()).subirNivel(anyLong(), anyLong());
    }

    @Test
    void rechazaSiLaWalletNoEsLaPropietaria() {
        itemEnCadena(10, OTRA_WALLET);

        assertThatThrownBy(() -> servicio.usarPiedra(ID_ITEM, WALLET)).isInstanceOf(AccesoDenegadoException.class);
        verify(gateway, never()).subirNivel(anyLong(), anyLong());
    }

    @Test
    void rechazaSiElItemYaEstaEnNivelMaximo() {
        itemEnCadena(NIVEL_MAXIMO, WALLET);

        assertThatThrownBy(() -> servicio.usarPiedra(ID_ITEM, WALLET))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("nivel maximo");
        verify(gateway, never()).subirNivel(anyLong(), anyLong());
    }

    @Test
    void rechazaSiNoTienePiedras() {
        itemEnCadena(10, WALLET);
        conPiedras(0);

        assertThatThrownBy(() -> servicio.usarPiedra(ID_ITEM, WALLET))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("piedras");
        verify(gateway, never()).subirNivel(anyLong(), anyLong());
    }

    @Test
    void siFallaLaBlockchainNoSeDescuentaLaPiedra() {
        itemEnCadena(10, WALLET);
        InventarioConsumible inventario = conPiedras(1);
        when(gateway.subirNivel(ID_ITEM, 15)).thenThrow(new BlockchainException("nodo caido"));

        assertThatThrownBy(() -> servicio.usarPiedra(ID_ITEM, WALLET)).isInstanceOf(BlockchainException.class);
        assertThat(inventario.getCantidad()).isEqualTo(1);
    }
}
