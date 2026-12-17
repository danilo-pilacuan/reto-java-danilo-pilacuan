package com.reto.clientes.event;

public record ClienteEvent(
        String tipo,
        Long clienteId,
        String nombre,
        String identificacion,
        Boolean estado) {

    public static ClienteEvent creado(Long clienteId, String nombre, String identificacion, Boolean estado) {
        return new ClienteEvent("CLIENTE_CREADO", clienteId, nombre, identificacion, estado);
    }

    public static ClienteEvent actualizado(Long clienteId, String nombre, String identificacion, Boolean estado) {
        return new ClienteEvent("CLIENTE_ACTUALIZADO", clienteId, nombre, identificacion, estado);
    }

    public static ClienteEvent eliminado(Long clienteId) {
        return new ClienteEvent("CLIENTE_ELIMINADO", clienteId, null, null, null);
    }
}
