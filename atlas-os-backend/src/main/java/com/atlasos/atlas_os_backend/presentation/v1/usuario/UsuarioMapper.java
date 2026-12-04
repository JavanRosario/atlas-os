package com.atlasos.atlas_os_backend.presentation.v1.usuario;

import com.atlasos.atlas_os_backend.domain.model.usuario.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    @Mapping(target = "empresaId", source = "empresa.id")
    @Mapping(target = "nomeEmpresa", source = "empresa.nomeFantasia")
    UsuarioResumoModel paraResumoModel(Usuario usuario);
}
