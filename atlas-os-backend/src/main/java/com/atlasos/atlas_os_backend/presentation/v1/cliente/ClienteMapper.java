package com.atlasos.atlas_os_backend.presentation.v1.cliente;

import com.atlasos.atlas_os_backend.domain.model.cliente.Cliente;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ClienteMapper {

    ClienteResumoModel paraResumoModel(Cliente cliente);
}
