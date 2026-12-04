package com.atlasos.atlas_os_backend.presentation.v1.ordemservico;

import com.atlasos.atlas_os_backend.domain.model.ordemservico.ChecklistEntrada;
import jakarta.validation.constraints.Size;

public record ChecklistEntradaInput(
        boolean liga,
        boolean telaQuebrada,
        boolean carregadorIncluso,
        boolean chipIncluso,
        @Size(max = 500, message = "Observações do checklist devem ter no máximo 500 caracteres.")
        String observacoesChecklist
) {
    public ChecklistEntrada paraDominio() {
        return new ChecklistEntrada(
                liga,
                telaQuebrada,
                carregadorIncluso,
                chipIncluso,
                observacoesChecklist != null && !observacoesChecklist.isBlank()
                        ? observacoesChecklist.strip()
                        : null
        );
    }
}
