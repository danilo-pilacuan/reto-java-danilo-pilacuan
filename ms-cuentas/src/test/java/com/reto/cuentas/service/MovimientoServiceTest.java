package com.reto.cuentas.service;

import com.reto.cuentas.dto.MovimientoRequest;
import com.reto.cuentas.entity.Cuenta;
import com.reto.cuentas.entity.Movimiento;
import com.reto.cuentas.exception.SaldoNoDisponibleException;
import com.reto.cuentas.repository.CuentaRepository;
import com.reto.cuentas.repository.MovimientoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovimientoServiceTest {

    @Mock
    private MovimientoRepository movimientoRepository;

    @Mock
    private CuentaRepository cuentaRepository;

    private MovimientoService movimientoService;

    @BeforeEach
    void setUp() {
        movimientoService = new MovimientoService(movimientoRepository, cuentaRepository);
    }

    private Cuenta cuentaConSaldo(String saldo) {
        return Cuenta.builder()
                .cuentaId(1L)
                .numeroCuenta("478758")
                .tipoCuenta("Ahorro")
                .saldoInicial(new BigDecimal(saldo))
                .saldoDisponible(new BigDecimal(saldo))
                .estado(Boolean.TRUE)
                .clienteId(1L)
                .build();
    }

    @Test
    @DisplayName("Deposito suma al saldo disponible y registra DEPOSITO")
    void depositoActualizaSaldo() {
        Cuenta cuenta = cuentaConSaldo("100");
        when(cuentaRepository.findByIdConBloqueo(1L)).thenReturn(Optional.of(cuenta));
        when(movimientoRepository.save(any(Movimiento.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        var response = movimientoService.registrar(MovimientoRequest.builder()
                .cuentaId(1L).valor(new BigDecimal("600")).build());

        assertThat(response.tipoMovimiento()).isEqualTo("DEPOSITO");
        assertThat(response.saldo()).isEqualByComparingTo(new BigDecimal("700"));
        ArgumentCaptor<Cuenta> captor = ArgumentCaptor.forClass(Cuenta.class);
        verify(cuentaRepository).save(captor.capture());
        assertThat(captor.getValue().getSaldoDisponible()).isEqualByComparingTo(new BigDecimal("700"));
    }

    @Test
    @DisplayName("Retiro resta del saldo disponible y registra RETIRO")
    void retiroActualizaSaldo() {
        Cuenta cuenta = cuentaConSaldo("2000");
        when(cuentaRepository.findByIdConBloqueo(1L)).thenReturn(Optional.of(cuenta));
        when(movimientoRepository.save(any(Movimiento.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        var response = movimientoService.registrar(MovimientoRequest.builder()
                .cuentaId(1L).valor(new BigDecimal("-575")).build());

        assertThat(response.tipoMovimiento()).isEqualTo("RETIRO");
        assertThat(response.saldo()).isEqualByComparingTo(new BigDecimal("1425"));
    }

    @Test
    @DisplayName("Retiro sin saldo lanza SaldoNoDisponibleException con mensaje exacto")
    void retiroSinSaldoLanzaExcepcion() {
        Cuenta cuenta = cuentaConSaldo("200");
        when(cuentaRepository.findByIdConBloqueo(1L)).thenReturn(Optional.of(cuenta));

        assertThatThrownBy(() -> movimientoService.registrar(MovimientoRequest.builder()
                .cuentaId(1L).valor(new BigDecimal("-1000")).build()))
                .isInstanceOf(SaldoNoDisponibleException.class)
                .hasMessage("Saldo no disponible");
    }

    @Test
    @DisplayName("Retiro igual al saldo exacto es permitido (borde)")
    void retiroSaldoExactoPermitido() {
        Cuenta cuenta = cuentaConSaldo("540");
        when(cuentaRepository.findByIdConBloqueo(1L)).thenReturn(Optional.of(cuenta));
        when(movimientoRepository.save(any(Movimiento.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        var response = movimientoService.registrar(MovimientoRequest.builder()
                .cuentaId(1L).valor(new BigDecimal("-540")).build());

        assertThat(response.saldo()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Cuenta inactiva rechaza movimientos")
    void cuentaInactivaRechazaMovimiento() {
        Cuenta cuenta = cuentaConSaldo("500");
        cuenta.setEstado(Boolean.FALSE);
        when(cuentaRepository.findByIdConBloqueo(1L)).thenReturn(Optional.of(cuenta));

        assertThatThrownBy(() -> movimientoService.registrar(MovimientoRequest.builder()
                .cuentaId(1L).valor(new BigDecimal("100")).build()))
                .isInstanceOf(SaldoNoDisponibleException.class)
                .hasMessage("Saldo no disponible");
    }
}
