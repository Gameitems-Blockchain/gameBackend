package com.upao.gameitems.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.upao.gameitems.config.PropiedadesApp;
import com.upao.gameitems.dto.response.UsarPiedraResponse;
import com.upao.gameitems.exception.ConflictoException;
import com.upao.gameitems.service.ItemService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ItemController.class)
@EnableConfigurationProperties(PropiedadesApp.class)
class ItemControllerTest {

    private static final String WALLET = "0x70997970C51812dc3A010C7d01b50e0d17dc79C8";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ItemService itemService;

    private String cuerpo(String wallet) {
        return "{\"wallet\":\"" + wallet + "\"}";
    }

    @Test
    void usarPiedraDevuelveElResultado() throws Exception {
        when(itemService.usarPiedra(7, WALLET)).thenReturn(new UsarPiedraResponse(7, 10, 15, "0xabc", 1));

        mockMvc.perform(post("/items/7/usar-piedra").contentType(MediaType.APPLICATION_JSON).content(cuerpo(WALLET)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nivelNuevo").value(15))
                .andExpect(jsonPath("$.hashTransaccion").value("0xabc"));
    }

    @Test
    void walletConFormatoInvalidoDevuelve400ConMensajeEnEspanol() throws Exception {
        mockMvc.perform(post("/items/7/usar-piedra").contentType(MediaType.APPLICATION_JSON).content(cuerpo("abc")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("La wallet debe tener el formato 0x seguido de 40 caracteres hexadecimales"));
    }

    @Test
    void unConflictoDeNegocioDevuelve409() throws Exception {
        when(itemService.usarPiedra(7, WALLET)).thenThrow(new ConflictoException("No tienes piedras moradas"));

        mockMvc.perform(post("/items/7/usar-piedra").contentType(MediaType.APPLICATION_JSON).content(cuerpo(WALLET)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("No tienes piedras moradas"));
    }
}
