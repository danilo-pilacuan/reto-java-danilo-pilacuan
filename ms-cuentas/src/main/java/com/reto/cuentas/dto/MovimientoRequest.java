package com.reto.cuentas.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record MovimientoRequest(
        @Size(max = 20) @jakarta.validation.constraints.Pattern(regexp = "^[0-9]+$", message = "numeroCuenta solo digitos")
        String numeroCuenta,
        Long cuentaId,
        @NotNull BigDecimal valor) {
}
