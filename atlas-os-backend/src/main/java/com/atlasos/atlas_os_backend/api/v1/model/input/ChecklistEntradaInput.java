package com.atlasos.atlas_os_backend.api.v1.model.input;

import com.atlasos.atlas_os_backend.domain.model.ChecklistEntrada;
import com.atlasos.atlas_os_backend.domain.model.StatusItemChecklist;
import jakarta.validation.constraints.Size;

public record ChecklistEntradaInput(
        boolean liga,
        boolean telaQuebrada,
        boolean carregadorIncluso,
        boolean chipIncluso,
        @Size(max = 500, message = "Observações do checklist devem ter no máximo 500 caracteres.")
        String observacoesChecklist,
        StatusItemChecklist somAltoFalante,
        StatusItemChecklist microfone,
        StatusItemChecklist conectorCarga,
        StatusItemChecklist lanternaFlash,
        StatusItemChecklist cameraFrontal,
        StatusItemChecklist cameraTraseira,
        StatusItemChecklist biometriaFaceId,
        StatusItemChecklist wifiSinal,
        StatusItemChecklist botoesFisicos
) {
    public ChecklistEntradaInput(
            boolean liga,
            boolean telaQuebrada,
            boolean carregadorIncluso,
            boolean chipIncluso,
            String observacoesChecklist
    ) {
        this(liga, telaQuebrada, carregadorIncluso, chipIncluso, observacoesChecklist,
                null, null, null, null, null, null, null, null, null);
    }

    public ChecklistEntrada paraDominio() {
        return new ChecklistEntrada(
                liga,
                telaQuebrada,
                carregadorIncluso,
                chipIncluso,
                observacoesChecklist != null && !observacoesChecklist.isBlank()
                        ? observacoesChecklist.strip()
                        : null,
                somAltoFalante,
                microfone,
                conectorCarga,
                lanternaFlash,
                cameraFrontal,
                cameraTraseira,
                biometriaFaceId,
                wifiSinal,
                botoesFisicos
        );
    }
}
