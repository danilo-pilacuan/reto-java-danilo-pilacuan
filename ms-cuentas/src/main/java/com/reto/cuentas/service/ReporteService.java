package com.reto.cuentas.service;

import com.reto.cuentas.dto.ReporteFila;
import com.reto.cuentas.entity.ClienteProyeccion;
import com.reto.cuentas.entity.Cuenta;
import com.reto.cuentas.entity.Movimiento;
import com.reto.cuentas.exception.RecursoNoEncontradoException;
import com.reto.cuentas.repository.ClienteProyeccionRepository;
import com.reto.cuentas.repository.CuentaRepository;
import com.reto.cuentas.repository.MovimientoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReporteService {

    private final MovimientoRepository movimientoRepository;
    private final CuentaRepository cuentaRepository;
    private final ClienteProyeccionRepository proyeccionRepository;

    public ReporteService(MovimientoRepository movimientoRepository,
                          CuentaRepository cuentaRepository,
                          ClienteProyeccionRepository proyeccionRepository) {
        this.movimientoRepository = movimientoRepository;
        this.cuentaRepository = cuentaRepository;
        this.proyeccionRepository = proyeccionRepository;
    }

    @Transactional(readOnly = true)
    public List<ReporteFila> generar(Long clienteId, LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            throw new RecursoNoEncontradoException("El rango de fechas es obligatorio");
        }
        if (hasta.isBefore(desde)) {
            throw new RecursoNoEncontradoException(
                    "La fecha final no puede ser anterior a la inicial");
        }
        String nombreCliente = proyeccionRepository.findById(clienteId)
                .map(ClienteProyeccion::getNombre)
                .orElse("Cliente " + clienteId);

        List<Movimiento> movimientos = movimientoRepository.buscarPorClienteYRango(
                clienteId, desde.atStartOfDay(), hasta.atTime(LocalTime.MAX));

        List<ReporteFila> filas = new ArrayList<>();
        for (Movimiento movimiento : movimientos) {
            Cuenta cuenta = movimiento.getCuenta();
            BigDecimal saldoAnterior = movimiento.getSaldo().subtract(movimiento.getValor());
            filas.add(new ReporteFila(
                    movimiento.getFecha().toLocalDate(),
                    nombreCliente,
                    cuenta.getNumeroCuenta(),
                    cuenta.getTipoCuenta(),
                    saldoAnterior,
                    cuenta.getEstado(),
                    movimiento.getValor(),
                    movimiento.getSaldo()));
        }
        return filas;
    }
}
