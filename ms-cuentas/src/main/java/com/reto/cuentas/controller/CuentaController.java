package com.reto.cuentas.controller;

import com.reto.cuentas.dto.CuentaRequest;
import com.reto.cuentas.dto.CuentaResponse;
import com.reto.cuentas.service.CuentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/cuentas")
@Tag(name = "Cuentas", description = "CRUD de cuentas (F1)")
public class CuentaController {

    private final CuentaService cuentaService;

    public CuentaController(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    @GetMapping
    @Operation(summary = "Lista todas las cuentas")
    public List<CuentaResponse> listar() {
        return cuentaService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una cuenta por id")
    public CuentaResponse obtener(@PathVariable Long id) {
        return cuentaService.obtenerPorId(id);
    }

    @PostMapping
    @Operation(summary = "Crea una cuenta")
    public ResponseEntity<CuentaResponse> crear(@Valid @RequestBody CuentaRequest request) {
        CuentaResponse response = cuentaService.crear(request);
        return ResponseEntity.created(URI.create("/api/cuentas/" + response.cuentaId()))
                .body(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza una cuenta completa")
    public CuentaResponse actualizar(@PathVariable Long id,
                                     @Valid @RequestBody CuentaRequest request) {
        return cuentaService.actualizar(id, request);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Actualiza parcialmente una cuenta")
    public CuentaResponse actualizarParcial(@PathVariable Long id,
                                            @Valid @RequestBody CuentaRequest request) {
        return cuentaService.actualizarParcial(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina (desactiva) una cuenta")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        cuentaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
