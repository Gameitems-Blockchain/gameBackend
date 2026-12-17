package com.upao.gameitems.controller;

import com.upao.gameitems.dto.request.WalletRequest;
import com.upao.gameitems.dto.response.UsarPiedraResponse;
import com.upao.gameitems.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @PostMapping("/{id}/usar-piedra")
    public UsarPiedraResponse usarPiedra(@PathVariable long id, @Valid @RequestBody WalletRequest solicitud) {
        return itemService.usarPiedra(id, solicitud.wallet());
    }
}
