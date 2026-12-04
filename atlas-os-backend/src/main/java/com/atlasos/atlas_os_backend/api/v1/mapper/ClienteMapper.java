package com.atlasos.atlas_os_backend.api.v1.mapper;

import com.atlasos.atlas_os_backend.api.v1.model.ClienteResumoModel;

import com.atlasos.atlas_os_backend.domain.model.Cliente;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ClienteMapper {

    ClienteResumoModel paraResumoModel(Cliente cliente);
}
