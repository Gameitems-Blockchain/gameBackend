package com.upao.gameitems.controller;

import com.upao.gameitems.dto.request.ComprarRequest;
import com.upao.gameitems.dto.response.CompraResponse;
import com.upao.gameitems.dto.response.ProductoResponse;
import com.upao.gameitems.service.TiendaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tienda")
public class TiendaController {

    private final TiendaService tiendaService;

    public TiendaController(TiendaService tiendaService) {
        this.tiendaService = tiendaService;
    }

    @GetMapping("/productos")
    public List<ProductoResponse> productos() {
        return tiendaService.productos();
    }

    @PostMapping("/comprar")
    public CompraResponse comprar(@Valid @RequestBody ComprarRequest solicitud) {
        return tiendaService.comprar(solicitud);
    }
}
