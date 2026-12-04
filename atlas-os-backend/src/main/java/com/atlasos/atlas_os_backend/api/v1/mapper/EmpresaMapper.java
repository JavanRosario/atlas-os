package com.atlasos.atlas_os_backend.api.v1.mapper;

import com.atlasos.atlas_os_backend.api.v1.model.EmpresaResumoModel;

import com.atlasos.atlas_os_backend.domain.model.Empresa;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EmpresaMapper {

    EmpresaResumoModel paraResumoModel(Empresa empresa);
}
