package com.atlasos.atlas_os_backend.presentation.v1.celular;

import com.atlasos.atlas_os_backend.domain.model.celular.Celular;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CelularMapper {

    List<CelularDto> paraListaDto(List<Celular> celulares);

    CelularDto paraDto(Celular celular);
}
