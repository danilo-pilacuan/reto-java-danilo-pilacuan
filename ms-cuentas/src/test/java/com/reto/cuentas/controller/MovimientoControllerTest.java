package com.reto.cuentas.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reto.cuentas.dto.MovimientoRequest;
import com.reto.cuentas.dto.MovimientoResponse;
import com.reto.cuentas.exception.RecursoNoEncontradoException;
import com.reto.cuentas.exception.SaldoNoDisponibleException;
import com.reto.cuentas.service.MovimientoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MovimientoController.class)
class MovimientoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MovimientoService movimientoService;

    @Test
    void depositoRetorna201() throws Exception {
        MovimientoRequest request = MovimientoRequest.builder()
                .numeroCuenta("225487")
                .valor(new BigDecimal("600"))
                .build();
        when(movimientoService.registrar(any(MovimientoRequest.class)))
                .thenReturn(new MovimientoResponse(1L, LocalDateTime.now(), "DEPOSITO",
                        new BigDecimal("600"), new BigDecimal("700"), "225487"));

        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipoMovimiento").value("DEPOSITO"))
                .andExpect(jsonPath("$.saldo").value(700));
    }

    @Test
    void saldoNoDisponibleRetorna409ConMensajeExacto() throws Exception {
        MovimientoRequest request = MovimientoRequest.builder()
                .numeroCuenta("496825")
                .valor(new BigDecimal("-1000"))
                .build();
        when(movimientoService.registrar(any(MovimientoRequest.class)))
                .thenThrow(new SaldoNoDisponibleException(MovimientoService.MENSAJE_SALDO_NO_DISPONIBLE));

        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("Saldo no disponible"));
    }

    @Test
    void cuentaInexistenteRetorna404() throws Exception {
        MovimientoRequest request = MovimientoRequest.builder()
                .numeroCuenta("000000")
                .valor(new BigDecimal("100"))
                .build();
        when(movimientoService.registrar(any(MovimientoRequest.class)))
                .thenThrow(new RecursoNoEncontradoException("Cuenta 000000 no existe"));

        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("RECURSO_NO_ENCONTRADO"));
    }

    @Test
    void movimientoSinValorRetorna400() throws Exception {
        MovimientoRequest request = MovimientoRequest.builder()
                .numeroCuenta("225487")
                .build();

        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("ERROR_VALIDACION"));
    }
}
