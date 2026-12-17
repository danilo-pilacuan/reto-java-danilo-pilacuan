package com.reto.cuentas.event;

public record ClienteEvent(
        String tipo,
        Long clienteId,
        String nombre,
        String identificacion,
        Boolean estado) {
}
