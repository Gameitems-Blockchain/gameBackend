package com.upao.gameitems.dto.request;

import com.upao.gameitems.util.Constantes;
import com.upao.gameitems.util.WalletValida;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ComprarRequest(
        @NotBlank(message = "La wallet es obligatoria") @WalletValida String wallet,
        @NotNull(message = "El producto es obligatorio") Long productoId,
        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad minima es 1")
        @Max(value = Constantes.CANTIDAD_MAXIMA_COMPRA, message = "La cantidad maxima por compra es 99")
        Integer cantidad) {
}
