package com.reto.clientes.mapper;

import com.reto.clientes.dto.ClienteRequest;
import com.reto.clientes.dto.ClienteResponse;
import com.reto.clientes.entity.Cliente;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ClienteMapper {

    @Mapping(target = "personaId", ignore = true)
    @Mapping(target = "estado", expression = "java(request.estado() == null || request.estado())")
    Cliente toEntity(ClienteRequest request);

    @Mapping(target = "clienteId", source = "personaId")
    @Mapping(target = "fechaRegistro", ignore = true)
    ClienteResponse toResponse(Cliente cliente);

    void updateEntity(ClienteRequest request, @MappingTarget Cliente cliente);
}
