package com.upao.gameitems.controller;

import com.upao.gameitems.dto.response.ElegibilidadResponse;
import com.upao.gameitems.service.ArenaService;
import com.upao.gameitems.util.WalletValida;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/arena")
public class ArenaController {

    private final ArenaService arenaService;

    public ArenaController(ArenaService arenaService) {
        this.arenaService = arenaService;
    }

    @GetMapping("/{id}/elegible")
    public ElegibilidadResponse elegible(
            @PathVariable long id,
            @RequestParam @NotBlank(message = "La wallet es obligatoria") @WalletValida String wallet) {
        return arenaService.elegibilidad(id, wallet);
    }
}
