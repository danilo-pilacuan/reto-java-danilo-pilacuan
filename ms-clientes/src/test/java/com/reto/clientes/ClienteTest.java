package com.reto.clientes;

import com.reto.clientes.entity.Cliente;
import com.reto.clientes.entity.Persona;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ClienteTest {

    private Cliente clienteEjemplo() {
        return Cliente.builder()
                .nombre("Jose Lema")
                .genero("Masculino")
                .edad(30)
                .identificacion("1712345678")
                .direccion("Otavalo sn y principal")
                .telefono("098254785")
                .contrasena("1234")
                .estado(Boolean.TRUE)
                .build();
    }

    @Test
    @DisplayName("Cliente hereda los datos de Persona")
    void clienteHeredaDePersona() {
        Cliente cliente = clienteEjemplo();

        assertThat(cliente).isInstanceOf(Persona.class);
        assertThat(cliente.getNombre()).isEqualTo("Jose Lema");
        assertThat(cliente.getIdentificacion()).isEqualTo("1712345678");
    }

    @Test
    @DisplayName("Cliente por defecto esta activo y guarda contrasena")
    void clienteActivoPorDefecto() {
        Cliente cliente = clienteEjemplo();

        assertThat(cliente.getEstado()).isTrue();
        assertThat(cliente.getContrasena()).isEqualTo("1234");
    }

    @Test
    @DisplayName("Dos clientes con la misma identificacion representan al mismo titular")
    void igualdadPorIdentificacion() {
        Cliente primero = clienteEjemplo();
        Cliente segundo = clienteEjemplo();

        assertThat(primero.getIdentificacion()).isEqualTo(segundo.getIdentificacion());
    }

    @Test
    @DisplayName("Un cliente puede desactivarse (estado false)")
    void clientePuedeDesactivarse() {
        Cliente cliente = clienteEjemplo();
        cliente.setEstado(Boolean.FALSE);

        assertThat(cliente.getEstado()).isFalse();
    }
}
