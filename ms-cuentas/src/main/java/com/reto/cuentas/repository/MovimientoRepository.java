package com.reto.cuentas.repository;

import com.reto.cuentas.entity.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    List<Movimiento> findByCuentaCuentaIdOrderByFechaAsc(Long cuentaId);

    @Query("select m from Movimiento m join fetch m.cuenta c " +
           "where c.clienteId = :clienteId and m.fecha between :desde and :hasta " +
           "order by m.fecha asc")
    List<Movimiento> buscarPorClienteYRango(@Param("clienteId") Long clienteId,
                                            @Param("desde") LocalDateTime desde,
                                            @Param("hasta") LocalDateTime hasta);
}
