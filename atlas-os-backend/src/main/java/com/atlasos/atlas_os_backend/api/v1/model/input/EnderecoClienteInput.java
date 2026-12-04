package com.atlasos.atlas_os_backend.api.v1.model.input;

import com.atlasos.atlas_os_backend.domain.model.EnderecoCliente;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(name = "EnderecoClienteInput", description = "Endereço completo opcional do cliente")
public record EnderecoClienteInput(
        @Schema(description = "CEP brasileiro (8 dígitos, com ou sem hífen)", example = "01310-100")
        @Pattern(regexp = "^$|^[0-9]{5}-?[0-9]{3}$", message = "CEP deve conter 8 dígitos no formato 00000-000.")
        String cep,

        @Schema(description = "Logradouro (rua, avenida, etc.)", example = "Avenida Paulista")
        @Size(max = 180, message = "Logradouro deve ter no máximo 180 caracteres.")
        String logradouro,

        @Schema(description = "Número do imóvel", example = "1578")
        @Size(max = 20, message = "Número deve ter no máximo 20 caracteres.")
        String numero,

        @Schema(description = "Complemento (apartamento, sala, bloco)", example = "Sala 42")
        @Size(max = 100, message = "Complemento deve ter no máximo 100 caracteres.")
        String complemento,

        @Schema(description = "Bairro", example = "Bela Vista")
        @Size(max = 100, message = "Bairro deve ter no máximo 100 caracteres.")
        String bairro,

        @Schema(description = "Cidade", example = "São Paulo")
        @Size(max = 100, message = "Cidade deve ter no máximo 100 caracteres.")
        String cidade,

        @Schema(description = "Sigla da Unidade Federativa (2 letras)", example = "SP")
        @Pattern(regexp = "^$|^[A-Za-z]{2}$", message = "UF deve conter exatamente 2 letras.")
        String uf
) {
    public EnderecoCliente paraDominio() {
        return new EnderecoCliente(cep, logradouro, numero, complemento, bairro, cidade, uf);
    }

    @Override
    public String toString() {
        return "EnderecoClienteInput[protegido]";
    }
}
