package com.atlasos.atlas_os_backend.api.v1.model.input;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "ClienteInput", description = "Dados para cadastro ou atualização de cliente")
public record ClienteInput(
        @Schema(description = "Nome completo do cliente", example = "Maria Silva")
        @NotBlank(message = "Nome do cliente é obrigatório.")
        @Size(max = 155, message = "Nome deve ter no máximo 155 caracteres.")
        String nome,

        @Schema(description = "CPF ou CNPJ (apenas números ou formatado)", example = "123.456.789-01")
        @Size(max = 18, message = "CPF/CNPJ inválido.")
        String cpfCnpj,

        @Schema(description = "Telefone ou WhatsApp de contato", example = "(11) 98888-1111")
        @NotBlank(message = "Telefone é obrigatório.")
        @Size(max = 20, message = "Telefone deve ter no máximo 20 caracteres.")
        String telefone,

        @Schema(description = "E-mail do cliente (opcional)", example = "maria@cliente.com")
        @Email(message = "E-mail inválido.")
        @Size(max = 255, message = "E-mail deve ter no máximo 255 caracteres.")
        String email,

        @Schema(description = "Observações adicionais (opcional)", example = "Prefere contato via WhatsApp")
        @Size(max = 500, message = "Observações devem ter no máximo 500 caracteres.")
        String observacoes,

        @Schema(description = "Endereço completo do cliente (opcional)")
        @Valid
        EnderecoClienteInput endereco
) {
    public ClienteInput(String nome, String cpfCnpj, String telefone, String email, String observacoes) {
        this(nome, cpfCnpj, telefone, email, observacoes, null);
    }

    @Override
    public String toString() {
        return "ClienteInput[protegido]";
    }
}
