package com.upao.gameitems.controller;

import com.upao.gameitems.dto.request.WalletRequest;
import com.upao.gameitems.dto.response.CompletarMisionResponse;
import com.upao.gameitems.dto.response.MisionResponse;
import com.upao.gameitems.service.MisionService;
import com.upao.gameitems.util.WalletValida;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/misiones")
public class MisionController {

    private final MisionService misionService;

    public MisionController(MisionService misionService) {
        this.misionService = misionService;
    }

    @GetMapping
    public List<MisionResponse> listar(@RequestParam(required = false) @WalletValida String wallet) {
        return misionService.listar(wallet);
    }

    @PostMapping("/{id}/completar")
    public CompletarMisionResponse completar(@PathVariable long id, @Valid @RequestBody WalletRequest solicitud) {
        return misionService.completar(id, solicitud.wallet());
    }
}
