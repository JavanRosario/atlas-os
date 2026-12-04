package com.atlasos.atlas_os_backend.api.v1.mapper;

import com.atlasos.atlas_os_backend.api.v1.model.UsuarioResumoModel;

import com.atlasos.atlas_os_backend.domain.model.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    @Mapping(target = "empresaId", source = "empresa.id")
    @Mapping(target = "nomeEmpresa", source = "empresa.nomeFantasia")
    UsuarioResumoModel paraResumoModel(Usuario usuario);
}
