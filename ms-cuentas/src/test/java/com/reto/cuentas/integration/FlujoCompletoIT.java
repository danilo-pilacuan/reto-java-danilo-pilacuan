package com.reto.cuentas.integration;

import com.reto.cuentas.dto.CuentaRequest;
import com.reto.cuentas.dto.CuentaResponse;
import com.reto.cuentas.dto.MovimientoRequest;
import com.reto.cuentas.dto.MovimientoResponse;
import com.reto.cuentas.dto.ReporteFila;
import com.reto.cuentas.entity.ClienteProyeccion;
import com.reto.cuentas.exception.SaldoNoDisponibleException;
import com.reto.cuentas.repository.ClienteProyeccionRepository;
import com.reto.cuentas.service.CuentaService;
import com.reto.cuentas.service.MovimientoService;
import com.reto.cuentas.service.ReporteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Testcontainers
class FlujoCompletoIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            DockerImageName.parse("postgres:16-alpine"));

    @Container
    static KafkaContainer kafka = new KafkaContainer(
            DockerImageName.parse("confluentinc/cp-kafka:7.6.1"));

    @DynamicPropertySource
    static void propiedades(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @Autowired
    private CuentaService cuentaService;

    @Autowired
    private MovimientoService movimientoService;

    @Autowired
    private ReporteService reporteService;

    @Autowired
    private ClienteProyeccionRepository proyeccionRepository;

    @Autowired
    private com.reto.cuentas.repository.CuentaRepository cuentaRepository;

    @Autowired
    private com.reto.cuentas.repository.MovimientoRepository movimientoRepository;

    private Long cuentaMarianela1;
    private Long cuentaMarianela2;

    @BeforeEach
    void sembrarDatos() {
        movimientoRepository.deleteAll();
        cuentaRepository.deleteAll();
        proyeccionRepository.deleteAll();
        // Simula el evento recibido por Kafka desde ms-clientes (proyeccion local)
        proyeccionRepository.save(ClienteProyeccion.builder()
                .clienteId(2L)
                .nombre("Marianela Montalvo")
                .identificacion("097548965")
                .estado(Boolean.TRUE)
                .build());

        CuentaResponse cuenta1 = cuentaService.crear(CuentaRequest.builder()
                .numeroCuenta("225487")
                .tipoCuenta("Corriente")
                .saldoInicial(new BigDecimal("100"))
                .estado(Boolean.TRUE)
                .clienteId(2L)
                .build());
        CuentaResponse cuenta2 = cuentaService.crear(CuentaRequest.builder()
                .numeroCuenta("496825")
                .tipoCuenta("Ahorros")
                .saldoInicial(new BigDecimal("540"))
                .estado(Boolean.TRUE)
                .clienteId(2L)
                .build());
        cuentaMarianela1 = cuenta1.cuentaId();
        cuentaMarianela2 = cuenta2.cuentaId();
    }

    @Test
    @DisplayName("Flujo completo: cuenta -> deposito/retiro -> reporte estado de cuenta (F6)")
    void flujoCompletoConReporte() {
        movimientoService.registrar(MovimientoRequest.builder()
                .cuentaId(cuentaMarianela1).valor(new BigDecimal("600")).build());
        movimientoService.registrar(MovimientoRequest.builder()
                .cuentaId(cuentaMarianela2).valor(new BigDecimal("-540")).build());

        List<ReporteFila> reporte = reporteService.generar(
                2L, LocalDate.now().minusDays(1), LocalDate.now().plusDays(1));

        assertThat(reporte).hasSize(2);
        assertThat(reporte).anySatisfy(fila -> {
            assertThat(fila.cliente()).isEqualTo("Marianela Montalvo");
            assertThat(fila.numeroCuenta()).isEqualTo("225487");
            assertThat(fila.tipo()).isEqualTo("Corriente");
            assertThat(fila.saldoInicial()).isEqualByComparingTo(new BigDecimal("100"));
            assertThat(fila.movimiento()).isEqualByComparingTo(new BigDecimal("600"));
            assertThat(fila.saldoDisponible()).isEqualByComparingTo(new BigDecimal("700"));
        });
        assertThat(reporte).anySatisfy(fila -> {
            assertThat(fila.numeroCuenta()).isEqualTo("496825");
            assertThat(fila.movimiento()).isEqualByComparingTo(new BigDecimal("-540"));
            assertThat(fila.saldoDisponible()).isEqualByComparingTo(BigDecimal.ZERO);
        });
    }

    @Test
    @DisplayName("Adversarial: retiro sin saldo dentro del flujo lanza 409 y no altera el reporte")
    void retiroSinSaldoNoRompeElFlujo() {
        assertThatThrownBy(() -> movimientoService.registrar(MovimientoRequest.builder()
                .cuentaId(cuentaMarianela1).valor(new BigDecimal("-1000")).build()))
                .isInstanceOf(SaldoNoDisponibleException.class)
                .hasMessage("Saldo no disponible");

        List<MovimientoResponse> movimientos = movimientoService.listarPorCuenta(cuentaMarianela1);
        assertThat(movimientos).isEmpty();

        CuentaResponse cuenta = cuentaService.obtenerPorId(cuentaMarianela1);
        assertThat(cuenta.saldoDisponible()).isEqualByComparingTo(new BigDecimal("100"));
    }
}
