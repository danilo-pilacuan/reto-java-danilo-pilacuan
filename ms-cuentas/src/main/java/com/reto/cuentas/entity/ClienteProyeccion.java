package com.reto.cuentas.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "cliente_proyeccion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteProyeccion {

    @Id
    @Column(name = "cliente_id")
    private Long clienteId;

    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @Column(name = "identificacion", length = 30)
    private String identificacion;

    @Column(name = "estado")
    private Boolean estado;
}
