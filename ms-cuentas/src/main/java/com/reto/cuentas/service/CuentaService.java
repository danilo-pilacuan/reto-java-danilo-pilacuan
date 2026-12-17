package com.reto.cuentas.service;

import com.reto.cuentas.dto.CuentaRequest;
import com.reto.cuentas.dto.CuentaResponse;
import com.reto.cuentas.entity.Cuenta;
import com.reto.cuentas.entity.ClienteProyeccion;
import com.reto.cuentas.exception.ConflictoNegocioException;
import com.reto.cuentas.exception.RecursoNoEncontradoException;
import com.reto.cuentas.repository.ClienteProyeccionRepository;
import com.reto.cuentas.repository.CuentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CuentaService {

    private final CuentaRepository cuentaRepository;
    private final ClienteProyeccionRepository proyeccionRepository;

    public CuentaService(CuentaRepository cuentaRepository,
                         ClienteProyeccionRepository proyeccionRepository) {
        this.cuentaRepository = cuentaRepository;
        this.proyeccionRepository = proyeccionRepository;
    }

    @Transactional(readOnly = true)
    public List<CuentaResponse> listar() {
        return cuentaRepository.findAll().stream().map(this::aResponse).toList();
    }

    @Transactional(readOnly = true)
    public CuentaResponse obtenerPorId(Long id) {
        return aResponse(buscarCuenta(id));
    }

    @Transactional
    public CuentaResponse crear(CuentaRequest request) {
        if (cuentaRepository.existsByNumeroCuenta(request.numeroCuenta())) {
            throw new ConflictoNegocioException(
                    "Ya existe una cuenta con el numero " + request.numeroCuenta());
        }
        Cuenta cuenta = Cuenta.builder()
                .numeroCuenta(request.numeroCuenta())
                .tipoCuenta(request.tipoCuenta())
                .saldoInicial(request.saldoInicial())
                .saldoDisponible(request.saldoInicial())
                .estado(request.estado())
                .clienteId(request.clienteId())
                .build();
        return aResponse(cuentaRepository.save(cuenta));
    }

    @Transactional
    public CuentaResponse actualizar(Long id, CuentaRequest request) {
        Cuenta cuenta = buscarCuenta(id);
        cuentaRepository.findByNumeroCuenta(request.numeroCuenta())
                .filter(otra -> !otra.getCuentaId().equals(id))
                .ifPresent(otra -> {
                    throw new ConflictoNegocioException(
                            "Ya existe una cuenta con el numero " + request.numeroCuenta());
                });
        cuenta.setNumeroCuenta(request.numeroCuenta());
        cuenta.setTipoCuenta(request.tipoCuenta());
        cuenta.setEstado(request.estado());
        cuenta.setClienteId(request.clienteId());
        return aResponse(cuentaRepository.save(cuenta));
    }

    @Transactional
    public CuentaResponse actualizarParcial(Long id, CuentaRequest request) {
        return actualizar(id, request);
    }

    @Transactional
    public void eliminar(Long id) {
        Cuenta cuenta = buscarCuenta(id);
        cuenta.setEstado(Boolean.FALSE);
        cuentaRepository.save(cuenta);
    }

    private Cuenta buscarCuenta(Long id) {
        return cuentaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cuenta " + id + " no existe"));
    }

    private CuentaResponse aResponse(Cuenta cuenta) {
        String nombreCliente = proyeccionRepository.findById(cuenta.getClienteId())
                .map(ClienteProyeccion::getNombre)
                .orElse("Cliente " + cuenta.getClienteId());
        return new CuentaResponse(cuenta.getCuentaId(), cuenta.getNumeroCuenta(),
                cuenta.getTipoCuenta(), cuenta.getSaldoInicial(), cuenta.getSaldoDisponible(),
                cuenta.getEstado(), cuenta.getClienteId(), nombreCliente);
    }
}
