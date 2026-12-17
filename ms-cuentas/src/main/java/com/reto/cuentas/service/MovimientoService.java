package com.reto.cuentas.service;

import com.reto.cuentas.dto.MovimientoRequest;
import com.reto.cuentas.dto.MovimientoResponse;
import com.reto.cuentas.entity.Cuenta;
import com.reto.cuentas.entity.Movimiento;
import com.reto.cuentas.exception.RecursoNoEncontradoException;
import com.reto.cuentas.exception.SaldoNoDisponibleException;
import com.reto.cuentas.repository.CuentaRepository;
import com.reto.cuentas.repository.MovimientoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class MovimientoService {

    public static final String MENSAJE_SALDO_NO_DISPONIBLE = "Saldo no disponible";
    private static final String TIPO_DEPOSITO = "DEPOSITO";
    private static final String TIPO_RETIRO = "RETIRO";

    private final MovimientoRepository movimientoRepository;
    private final CuentaRepository cuentaRepository;

    public MovimientoService(MovimientoRepository movimientoRepository,
                             CuentaRepository cuentaRepository) {
        this.movimientoRepository = movimientoRepository;
        this.cuentaRepository = cuentaRepository;
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponse> listar() {
        return movimientoRepository.findAll().stream().map(this::aResponse).toList();
    }

    @Transactional(readOnly = true)
    public MovimientoResponse obtenerPorId(Long id) {
        return movimientoRepository.findById(id).map(this::aResponse)
                .orElseThrow(() -> new RecursoNoEncontradoException("Movimiento " + id + " no existe"));
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponse> listarPorCuenta(Long cuentaId) {
        return movimientoRepository.findByCuentaCuentaIdOrderByFechaAsc(cuentaId).stream()
                .map(this::aResponse)
                .toList();
    }

    @Transactional
    public MovimientoResponse registrar(MovimientoRequest request) {
        Cuenta cuenta = resolverCuenta(request);
        if (!Boolean.TRUE.equals(cuenta.getEstado())) {
            throw new SaldoNoDisponibleException(MENSAJE_SALDO_NO_DISPONIBLE);
        }
        BigDecimal valor = request.valor();
        BigDecimal nuevoSaldo = cuenta.getSaldoDisponible().add(valor);
        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoNoDisponibleException(MENSAJE_SALDO_NO_DISPONIBLE);
        }
        cuenta.setSaldoDisponible(nuevoSaldo);
        cuentaRepository.save(cuenta);

        Movimiento movimiento = Movimiento.builder()
                .tipoMovimiento(valor.signum() >= 0 ? TIPO_DEPOSITO : TIPO_RETIRO)
                .valor(valor)
                .saldo(nuevoSaldo)
                .cuenta(cuenta)
                .build();
        return aResponse(movimientoRepository.save(movimiento));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!movimientoRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Movimiento " + id + " no existe");
        }
        movimientoRepository.deleteById(id);
    }

    private Cuenta resolverCuenta(MovimientoRequest request) {
        if (request.cuentaId() != null) {
            return cuentaRepository.findByIdConBloqueo(request.cuentaId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "Cuenta " + request.cuentaId() + " no existe"));
        }
        if (request.numeroCuenta() != null) {
            return cuentaRepository.findByNumeroCuenta(request.numeroCuenta())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "Cuenta " + request.numeroCuenta() + " no existe"));
        }
        throw new RecursoNoEncontradoException("Debe indicar cuentaId o numeroCuenta");
    }

    private MovimientoResponse aResponse(Movimiento movimiento) {
        return new MovimientoResponse(movimiento.getMovimientoId(), movimiento.getFecha(),
                movimiento.getTipoMovimiento(), movimiento.getValor(), movimiento.getSaldo(),
                movimiento.getCuenta().getNumeroCuenta());
    }
}
