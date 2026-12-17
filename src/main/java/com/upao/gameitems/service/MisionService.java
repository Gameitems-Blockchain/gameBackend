package com.upao.gameitems.service;

import com.upao.gameitems.dto.response.CompletarMisionResponse;
import com.upao.gameitems.dto.response.MisionResponse;
import java.util.List;

public interface MisionService {

    List<MisionResponse> listar(String wallet);

    CompletarMisionResponse completar(long misionId, String wallet);
}
