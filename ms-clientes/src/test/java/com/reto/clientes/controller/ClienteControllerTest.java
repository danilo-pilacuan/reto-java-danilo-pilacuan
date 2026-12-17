package com.reto.clientes.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reto.clientes.dto.ClienteRequest;
import com.reto.clientes.dto.ClienteResponse;
import com.reto.clientes.exception.ConflictoNegocioException;
import com.reto.clientes.exception.RecursoNoEncontradoException;
import com.reto.clientes.service.ClienteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClienteController.class)
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClienteService clienteService;

    private ClienteRequest request() {
        return ClienteRequest.builder()
                .nombre("Jose Lema")
                .genero("Masculino")
                .edad(30)
                .identificacion("1712345678")
                .direccion("Otavalo sn y principal")
                .telefono("098254785")
                .contrasena("1234")
                .estado(true)
                .build();
    }

    @Test
    void crearClienteRetorna201() throws Exception {
        when(clienteService.crear(any(ClienteRequest.class)))
                .thenReturn(new ClienteResponse(1L, "Jose Lema", "Masculino", 30,
                        "1712345678", "Otavalo sn y principal", "098254785", true, null));

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clienteId").value(1))
                .andExpect(jsonPath("$.nombre").value("Jose Lema"));
    }

    @Test
    void listarClientesRetorna200() throws Exception {
        when(clienteService.listar()).thenReturn(List.of(
                new ClienteResponse(1L, "Jose Lema", "Masculino", 30,
                        "1712345678", null, null, true, null)));

        mockMvc.perform(get("/api/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Jose Lema"));
    }

    @Test
    void clienteInexistenteRetorna404() throws Exception {
        when(clienteService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException("Cliente 99 no existe"));

        mockMvc.perform(get("/api/clientes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("RECURSO_NO_ENCONTRADO"));
    }

    @Test
    void identificacionDuplicadaRetorna409() throws Exception {
        when(clienteService.crear(any(ClienteRequest.class)))
                .thenThrow(new ConflictoNegocioException(
                        "Ya existe un cliente con la identificacion 1712345678"));

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("CONFLICTO_NEGOCIO"));
    }

    @Test
    void clienteSinNombreRetorna400() throws Exception {
        ClienteRequest invalido = ClienteRequest.builder()
                .nombre("")
                .genero("Masculino")
                .edad(30)
                .identificacion("1712345678")
                .contrasena("1234")
                .build();

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("ERROR_VALIDACION"));
    }

    @Test
    void actualizarClienteRetorna200() throws Exception {
        when(clienteService.actualizar(eq(1L), any(ClienteRequest.class)))
                .thenReturn(new ClienteResponse(1L, "Jose Lema Actualizado", "Masculino", 30,
                        "1712345678", null, null, true, null));

        mockMvc.perform(put("/api/clientes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Jose Lema Actualizado"));
    }
}
