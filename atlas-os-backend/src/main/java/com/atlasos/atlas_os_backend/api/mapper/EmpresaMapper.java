package com.atlasos.atlas_os_backend.api.mapper;

import com.atlasos.atlas_os_backend.api.dto.model.EmpresaResumoModel;

import com.atlasos.atlas_os_backend.domain.model.Empresa;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EmpresaMapper {

    EmpresaResumoModel paraResumoModel(Empresa empresa);
}
