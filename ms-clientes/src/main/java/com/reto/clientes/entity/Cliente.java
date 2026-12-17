package com.reto.clientes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "cliente")
@PrimaryKeyJoinColumn(name = "cliente_id", referencedColumnName = "persona_id")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Cliente extends Persona {

    @Column(name = "contrasena", nullable = false, length = 60)
    private String contrasena;

    @Column(name = "estado", nullable = false)
    private Boolean estado = Boolean.TRUE;
}
