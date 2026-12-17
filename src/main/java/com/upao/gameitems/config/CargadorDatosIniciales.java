package com.upao.gameitems.config;

import com.upao.gameitems.domain.entity.Mision;
import com.upao.gameitems.domain.entity.ProductoTienda;
import com.upao.gameitems.domain.enums.TipoProducto;
import com.upao.gameitems.repository.MisionRepository;
import com.upao.gameitems.repository.ProductoTiendaRepository;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class CargadorDatosIniciales implements ApplicationRunner {

    private static final long PRECIO_PIEDRA_MORADA = 100;

    private static final List<Mision> MISIONES = List.of(
            new Mision("La Cueva del Dragon", "Derrota al guardian de la cueva y recupera su tesoro.", 150),
            new Mision("El Bosque Encantado", "Recolecta los cristales perdidos entre los arboles.", 100),
            new Mision("La Torre de Hielo", "Sube hasta la cima de la torre y vence al hechicero.", 200),
            new Mision("Las Minas Olvidadas", "Despeja las galerias de las criaturas que las habitan.", 150),
            new Mision("El Templo del Sol", "Resuelve los acertijos del templo antiguo.", 200));

    private static final ProductoTienda PIEDRA_MORADA = new ProductoTienda(
            "Piedra morada",
            "Consumible que sube el nivel de un item cuando se usa sobre el.",
            TipoProducto.PIEDRA_MORADA,
            PRECIO_PIEDRA_MORADA);

    private final MisionRepository misiones;
    private final ProductoTiendaRepository productos;

    public CargadorDatosIniciales(MisionRepository misiones, ProductoTiendaRepository productos) {
        this.misiones = misiones;
        this.productos = productos;
    }

    @Override
    public void run(ApplicationArguments argumentos) {
        if (misiones.count() == 0) {
            misiones.saveAll(MISIONES);
        }
        if (productos.count() == 0) {
            productos.save(PIEDRA_MORADA);
        }
    }
}
