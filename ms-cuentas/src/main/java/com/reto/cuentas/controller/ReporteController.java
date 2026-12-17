package com.reto.cuentas.controller;

import com.reto.cuentas.dto.ReporteFila;
import com.reto.cuentas.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@Tag(name = "Reportes", description = "Reporte estado de cuenta (F4)")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping
    @Operation(summary = "Estado de cuenta por rango de fechas y cliente",
            description = "fecha=YYYY-MM-DD,YYYY-MM-DD&clienteId=1")
    public List<ReporteFila> estadoDeCuenta(@RequestParam String fecha,
                                            @RequestParam Long clienteId) {
        String[] partes = fecha.split(",");
        if (partes.length != 2) {
            throw new IllegalArgumentException(
                    "El parametro fecha debe tener el formato inicio,fin (YYYY-MM-DD,YYYY-MM-DD)");
        }
        try {
            LocalDate desde = LocalDate.parse(partes[0].trim());
            LocalDate hasta = LocalDate.parse(partes[1].trim());
            return reporteService.generar(clienteId, desde, hasta);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "Fechas invalidas; use el formato YYYY-MM-DD,YYYY-MM-DD", ex);
        }
    }
}
