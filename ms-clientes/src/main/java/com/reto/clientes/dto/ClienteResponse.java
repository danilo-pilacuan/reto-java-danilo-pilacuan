package com.reto.clientes.dto;

import java.time.LocalDateTime;

public record ClienteResponse(
        Long clienteId,
        String nombre,
        String genero,
        Integer edad,
        String identificacion,
        String direccion,
        String telefono,
        Boolean estado,
        LocalDateTime fechaRegistro) {
}
