package com.upao.gameitems;

import static org.assertj.core.api.Assertions.assertThat;

import com.upao.gameitems.blockchain.GameItemsGateway;
import com.upao.gameitems.repository.MisionRepository;
import com.upao.gameitems.repository.ProductoTiendaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:pruebas")
class GameItemsApplicationTests {

    @MockitoBean
    private GameItemsGateway gateway;

    @Autowired
    private MisionRepository misiones;

    @Autowired
    private ProductoTiendaRepository productos;

    @Test
    void arrancaYCargaMisionesYTienda() {
        assertThat(misiones.count()).isEqualTo(5);
        assertThat(productos.count()).isEqualTo(1);
    }
}
