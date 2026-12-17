package com.reto.cuentas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CuentaRequest(
        @NotBlank @Size(max = 20) @Pattern(regexp = "^[0-9]+$", message = "numeroCuenta solo digitos") String numeroCuenta,
        @NotBlank @Size(max = 20) String tipoCuenta,
        @NotNull @PositiveOrZero BigDecimal saldoInicial,
        @NotNull Boolean estado,
        @NotNull Long clienteId) {
}
