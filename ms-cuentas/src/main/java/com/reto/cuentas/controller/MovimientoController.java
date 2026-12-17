package com.reto.cuentas.controller;

import com.reto.cuentas.dto.MovimientoRequest;
import com.reto.cuentas.dto.MovimientoResponse;
import com.reto.cuentas.service.MovimientoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/movimientos")
@Tag(name = "Movimientos", description = "CRUD y registro de movimientos (F1, F2, F3)")
public class MovimientoController {

    private final MovimientoService movimientoService;

    public MovimientoController(MovimientoService movimientoService) {
        this.movimientoService = movimientoService;
    }

    @GetMapping
    @Operation(summary = "Lista todos los movimientos")
    public List<MovimientoResponse> listar() {
        return movimientoService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un movimiento por id")
    public MovimientoResponse obtener(@PathVariable Long id) {
        return movimientoService.obtenerPorId(id);
    }

    @GetMapping("/cuenta/{cuentaId}")
    @Operation(summary = "Lista movimientos de una cuenta")
    public List<MovimientoResponse> listarPorCuenta(@PathVariable Long cuentaId) {
        return movimientoService.listarPorCuenta(cuentaId);
    }

    @PostMapping
    @Operation(summary = "Registra un movimiento (positivo deposito, negativo retiro)")
    public ResponseEntity<MovimientoResponse> registrar(@Valid @RequestBody MovimientoRequest request) {
        MovimientoResponse response = movimientoService.registrar(request);
        return ResponseEntity.created(URI.create("/api/movimientos/" + response.movimientoId()))
                .body(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina un movimiento")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        movimientoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
