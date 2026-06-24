package com.devsu.clientes.mapper;

import com.devsu.clientes.domain.Cliente;
import com.devsu.clientes.dto.ClientePatchDto;
import com.devsu.clientes.dto.ClienteRequestDto;
import com.devsu.clientes.dto.ClienteResponseDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper
public interface ClienteMapper {

    @Mapping(target = "contrasena", ignore = true)
    Cliente toEntity(ClienteRequestDto dto);

    ClienteResponseDto toResponseDto(Cliente entity);

    @Mapping(target = "identificacion", ignore = true)
    @Mapping(target = "clienteId", ignore = true)
    @Mapping(target = "contrasena", ignore = true)
    void updateFromRequest(ClienteRequestDto dto, @MappingTarget Cliente entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "identificacion", ignore = true)
    @Mapping(target = "clienteId", ignore = true)
    @Mapping(target = "contrasena", ignore = true)
    void patchFromDto(ClientePatchDto dto, @MappingTarget Cliente entity);
}
