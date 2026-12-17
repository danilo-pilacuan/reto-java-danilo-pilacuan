package com.reto.clientes.exception;

import java.time.LocalDateTime;

public record ErrorBody(
        LocalDateTime timestamp,
        String codigo,
        String mensaje,
        String detalle) {
}
