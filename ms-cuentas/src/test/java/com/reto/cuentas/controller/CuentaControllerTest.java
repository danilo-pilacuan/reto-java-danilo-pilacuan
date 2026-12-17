package com.reto.cuentas.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reto.cuentas.dto.CuentaRequest;
import com.reto.cuentas.dto.CuentaResponse;
import com.reto.cuentas.exception.ConflictoNegocioException;
import com.reto.cuentas.exception.RecursoNoEncontradoException;
import com.reto.cuentas.service.CuentaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CuentaController.class)
class CuentaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CuentaService cuentaService;

    private CuentaRequest request() {
        return CuentaRequest.builder()
                .numeroCuenta("478758")
                .tipoCuenta("Ahorro")
                .saldoInicial(new BigDecimal("2000"))
                .estado(true)
                .clienteId(1L)
                .build();
    }

    @Test
    void crearCuentaRetorna201() throws Exception {
        when(cuentaService.crear(any(CuentaRequest.class)))
                .thenReturn(new CuentaResponse(1L, "478758", "Ahorro",
                        new BigDecimal("2000"), new BigDecimal("2000"), true, 1L, "Jose Lema"));

        mockMvc.perform(post("/api/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numeroCuenta").value("478758"))
                .andExpect(jsonPath("$.nombreCliente").value("Jose Lema"));
    }

    @Test
    void listarCuentasRetorna200() throws Exception {
        when(cuentaService.listar()).thenReturn(List.of(
                new CuentaResponse(1L, "478758", "Ahorro",
                        new BigDecimal("2000"), new BigDecimal("2000"), true, 1L, "Jose Lema")));

        mockMvc.perform(get("/api/cuentas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numeroCuenta").value("478758"));
    }

    @Test
    void cuentaInexistenteRetorna404() throws Exception {
        when(cuentaService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException("Cuenta 99 no existe"));

        mockMvc.perform(get("/api/cuentas/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("RECURSO_NO_ENCONTRADO"));
    }

    @Test
    void numeroCuentaDuplicadoRetorna409() throws Exception {
        when(cuentaService.crear(any(CuentaRequest.class)))
                .thenThrow(new ConflictoNegocioException("Ya existe una cuenta con el numero 478758"));

        mockMvc.perform(post("/api/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("CONFLICTO_NEGOCIO"));
    }

    @Test
    void saldoInicialNegativoRetorna400() throws Exception {
        CuentaRequest invalido = CuentaRequest.builder()
                .numeroCuenta("478758")
                .tipoCuenta("Ahorro")
                .saldoInicial(new BigDecimal("-100"))
                .estado(true)
                .clienteId(1L)
                .build();

        mockMvc.perform(post("/api/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("ERROR_VALIDACION"));
    }
}
