package com.atlasos.atlas_os_backend.presentation.v1.empresa;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record EmpresaCadastroInput(
        @NotBlank(message = "Nome fantasia é obrigatório.")
        @Size(max = 155, message = "Nome fantasia deve ter no máximo 155 caracteres.")
        String nomeFantasia,

        @NotBlank(message = "CNPJ é obrigatório.")
        @Size(max = 18, message = "CNPJ inválido.")
        String cnpj,

        @Size(max = 20, message = "Telefone deve ter no máximo 20 caracteres.")
        String telefone,

        @Size(max = 500, message = "URL do logo deve ter no máximo 500 caracteres.")
        String logoUrl,

        Boolean statusAssinatura,

        @NotNull(message = "Data de validade da assinatura é obrigatória.")
        Instant validade,

        @NotNull(message = "Dados do gerente inicial são obrigatórios.")
        @Valid
        GerenteInicialInput gerenteInicial
) {
    public record GerenteInicialInput(
            @NotBlank(message = "Nome do gerente é obrigatório.")
            @Size(max = 155, message = "Nome do gerente deve ter no máximo 155 caracteres.")
            String nome,

            @NotBlank(message = "E-mail do gerente é obrigatório.")
            @Email(message = "E-mail do gerente inválido.")
            @Size(max = 255, message = "E-mail do gerente deve ter no máximo 255 caracteres.")
            String email,

            @NotBlank(message = "Senha do gerente é obrigatória.")
            @Size(min = 8, max = 72, message = "Senha do gerente deve ter entre 8 e 72 caracteres.")
            String senha
    ) {
        @Override
        public String toString() {
            return "GerenteInicialInput[senha=[PROTECTED]]";
        }
    }

    @Override
    public String toString() {
        return "EmpresaCadastroInput[nomeFantasia=" + nomeFantasia + ", statusAssinatura=" + statusAssinatura + "]";
    }
}
