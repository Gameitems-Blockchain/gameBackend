package com.upao.gameitems.exception;

import java.time.Instant;

public record ErrorResponse(int estado, String error, String mensaje, Instant fecha) {
}
