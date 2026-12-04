package com.atlasos.atlas_os_backend.api.v1.mapper;

import com.atlasos.atlas_os_backend.api.v1.model.CelularDto;

import com.atlasos.atlas_os_backend.domain.model.Celular;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CelularMapper {

    List<CelularDto> paraListaDto(List<Celular> celulares);

    CelularDto paraDto(Celular celular);
}
