package com.atlasos.atlas_os_backend.presentation.v1.empresa;

import com.atlasos.atlas_os_backend.domain.model.empresa.Empresa;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EmpresaMapper {

    EmpresaResumoModel paraResumoModel(Empresa empresa);
}
