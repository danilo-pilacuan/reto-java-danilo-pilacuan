package com.reto.clientes.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record ClienteRequest(
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank @Size(max = 20) String genero,
        @NotNull @Min(0) @Max(150) Integer edad,
        @NotBlank @Size(max = 30) String identificacion,
        @Size(max = 200) String direccion,
        @Pattern(regexp = "^[0-9+\\- ]{0,20}$", message = "telefono solo admite digitos y + -") String telefono,
        @NotBlank @Size(max = 60) String contrasena,
        Boolean estado) {
}
