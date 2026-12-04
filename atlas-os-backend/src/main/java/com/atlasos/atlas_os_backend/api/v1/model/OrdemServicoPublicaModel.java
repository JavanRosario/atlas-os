package com.atlasos.atlas_os_backend.api.v1.model;

import com.atlasos.atlas_os_backend.domain.model.OrdemServico;
import com.atlasos.atlas_os_backend.domain.model.StatusOrdemServico;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Projeção pública e sanitizada (LGPD) da Ordem de Serviço para o Portal do Cliente.
 * Não expõe CPF/CNPJ, telefone, e-mail, IMEI completo nem identificadores internos.
 */
@Schema(name = "OrdemServicoPublica", description = "Dados públicos sanitizados (LGPD) para acompanhamento da OS pelo cliente")
public record OrdemServicoPublicaModel(
        String codigoPublico,
        String nomeEmpresa,
        String telefoneEmpresa,
        String primeiroNomeCliente,
        String marcaAparelho,
        String modeloAparelho,
        StatusOrdemServico status,
        String descricaoStatus,
        String relatoCliente,
        String laudoTecnico,
        BigDecimal valorMaoDeObra,
        BigDecimal valorPecas,
        BigDecimal valorDesconto,
        BigDecimal valorTotal,
        Integer garantiaDias,
        OffsetDateTime garantiaAte,
        OffsetDateTime previstaEntregaEm,
        OffsetDateTime criadoEm,
        boolean podeAprovarOuReprovar,
        List<HistoricoPublicoItem> historico
) {
    public record HistoricoPublicoItem(
            StatusOrdemServico status,
            String descricaoStatus,
            String observacao,
            OffsetDateTime ocorridoEm
    ) {
    }

    public static OrdemServicoPublicaModel de(OrdemServico os) {
        String primeiroNome = extrairPrimeiroNome(os.getCliente().getNome());
        List<HistoricoPublicoItem> historicoPublico = os.getHistorico().stream()
                .map(h -> new HistoricoPublicoItem(
                        h.getStatusNovo(),
                        h.getStatusNovo().getDescricao(),
                        h.getObservacao(),
                        h.getOcorridoEm()
                ))
                .toList();

        return new OrdemServicoPublicaModel(
                os.getCodigoPublico(),
                os.getEmpresa().getNomeFantasia(),
                os.getEmpresa().getTelefone(),
                primeiroNome,
                os.getAparelho().getMarca(),
                os.getAparelho().getModelo(),
                os.getStatus(),
                os.getStatus().getDescricao(),
                os.getRelatoCliente(),
                os.getLaudoTecnico(),
                os.getValorMaoDeObra(),
                os.getValorPecas(),
                os.getValorDesconto(),
                os.getValorTotal(),
                os.getGarantiaDias(),
                os.calcularGarantiaAte(),
                os.getPrevistaEntregaEm(),
                os.getCriadoEm(),
                os.getStatus() == StatusOrdemServico.AGUARDANDO_APROVACAO,
                historicoPublico
        );
    }

    private static String extrairPrimeiroNome(String nomeCompleto) {
        if (nomeCompleto == null || nomeCompleto.isBlank()) {
            return "Cliente";
        }
        String limpo = nomeCompleto.strip();
        int espaco = limpo.indexOf(' ');
        return espaco > 0 ? limpo.substring(0, espaco) : limpo;
    }

    @Override
    public String toString() {
        return "OrdemServicoPublicaModel[codigoPublico=" + codigoPublico + ", status=" + status + "]";
    }
}
