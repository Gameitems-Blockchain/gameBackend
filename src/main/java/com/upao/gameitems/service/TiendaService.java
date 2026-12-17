package com.upao.gameitems.service;

import com.upao.gameitems.dto.request.ComprarRequest;
import com.upao.gameitems.dto.response.CompraResponse;
import com.upao.gameitems.dto.response.ProductoResponse;
import java.util.List;

public interface TiendaService {

    List<ProductoResponse> productos();

    CompraResponse comprar(ComprarRequest solicitud);
}
