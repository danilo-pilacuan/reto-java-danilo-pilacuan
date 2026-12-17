package com.reto.cuentas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReporteFila(
        LocalDate fecha,
        String cliente,
        String numeroCuenta,
        String tipo,
        BigDecimal saldoInicial,
        Boolean estado,
        BigDecimal movimiento,
        BigDecimal saldoDisponible) {
}
