package com.atlasos.atlas_os_backend.presentation.v1.cliente;

import com.atlasos.atlas_os_backend.domain.model.cliente.Aparelho;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AparelhoMapper {

    @Mapping(target = "clienteId", source = "cliente.id")
    @Mapping(target = "nomeCliente", source = "cliente.nome")
    @Mapping(target = "celularId", source = "celularCatalogo.id")
    AparelhoResumoModel paraResumoModel(Aparelho aparelho);
}
