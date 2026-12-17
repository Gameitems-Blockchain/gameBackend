package com.upao.gameitems.controller;

import com.upao.gameitems.dto.response.InventarioResponse;
import com.upao.gameitems.dto.response.JugadorResponse;
import com.upao.gameitems.service.JugadorService;
import com.upao.gameitems.util.WalletValida;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/jugadores")
public class JugadorController {

    private final JugadorService jugadorService;

    public JugadorController(JugadorService jugadorService) {
        this.jugadorService = jugadorService;
    }

    @GetMapping("/{wallet}")
    public JugadorResponse obtener(@PathVariable @WalletValida String wallet) {
        return jugadorService.obtener(wallet);
    }

    @GetMapping("/{wallet}/inventario")
    public InventarioResponse inventario(@PathVariable @WalletValida String wallet) {
        return jugadorService.inventario(wallet);
    }
}
