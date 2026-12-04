package com.atlasos.atlas_os_backend.api.v1.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "EnderecoClienteModel", description = "Endereço completo cadastrado do cliente")
public record EnderecoClienteModel(
        String cep,
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String cidade,
        String uf
) {
    @Override
    public String toString() {
        return "EnderecoClienteModel[protegido]";
    }
}
