package com.reto.cuentas.repository;

import com.reto.cuentas.entity.ClienteProyeccion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClienteProyeccionRepository extends JpaRepository<ClienteProyeccion, Long> {
}
