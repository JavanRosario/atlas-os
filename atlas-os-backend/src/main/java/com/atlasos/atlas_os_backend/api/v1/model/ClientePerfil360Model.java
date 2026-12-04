package com.atlasos.atlas_os_backend.api.v1.model;

import com.atlasos.atlas_os_backend.domain.model.StatusOrdemServico;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Schema(name = "ClientePerfil360Model", description = "Visão 360° do cliente com indicadores de reparos, avaliação e histórico de OS")
public record ClientePerfil360Model(
        ClienteResumoModel cliente,
        long totalAparelhosCadastrados,
        long totalOrdensServico,
        long totalReparosConcluidos,
        BigDecimal valorTotalGasto,
        List<OrdemServicoHistoricoClienteModel> ordensServico
) {
    public record OrdemServicoHistoricoClienteModel(
            Long id,
            String codigoPublico,
            StatusOrdemServico status,
            String descricaoAparelho,
            BigDecimal valorTotal,
            OffsetDateTime criadoEm,
            OffsetDateTime concluidaEm,
            OffsetDateTime entregueEm
    ) {
    }

    @Override
    public String toString() {
        return "ClientePerfil360Model[clienteId=" + (cliente != null ? cliente.id() : null)
                + ", totalOrdensServico=" + totalOrdensServico + "]";
    }
}
