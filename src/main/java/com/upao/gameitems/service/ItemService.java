package com.upao.gameitems.service;

import com.upao.gameitems.dto.response.UsarPiedraResponse;

public interface ItemService {

    UsarPiedraResponse usarPiedra(long idItem, String wallet);
}
