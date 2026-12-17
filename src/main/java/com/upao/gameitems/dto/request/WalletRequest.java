package com.upao.gameitems.dto.request;

import com.upao.gameitems.util.WalletValida;
import jakarta.validation.constraints.NotBlank;

public record WalletRequest(
        @NotBlank(message = "La wallet es obligatoria") @WalletValida String wallet) {
}
