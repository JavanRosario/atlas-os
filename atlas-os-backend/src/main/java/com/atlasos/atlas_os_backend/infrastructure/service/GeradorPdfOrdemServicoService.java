package com.atlasos.atlas_os_backend.infrastructure.service;

import com.atlasos.atlas_os_backend.core.security.SecurityChecks;
import com.atlasos.atlas_os_backend.domain.exception.NegocioException;
import com.atlasos.atlas_os_backend.domain.model.ChecklistEntrada;
import com.atlasos.atlas_os_backend.domain.model.OrdemServico;
import com.atlasos.atlas_os_backend.domain.exception.OrdemServicoNaoEncontradaException;
import com.atlasos.atlas_os_backend.domain.repository.OrdemServicoRepository;
import com.atlasos.atlas_os_backend.domain.model.StatusOrdemServico;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Gerador de PDF leve e de alta performance (OpenPDF + ZXing QR Code) para
 * Comprovante de Entrada e Termo de Garantia da Ordem de Serviço.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GeradorPdfOrdemServicoService {

    private static final Locale PT_BR = Locale.of("pt", "BR");
    private static final DateTimeFormatter FORMATADOR_DATA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.of("America/Sao_Paulo"));
    private static final DateTimeFormatter FORMATADOR_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy").withZone(ZoneId.of("America/Sao_Paulo"));

    private static final Color AZUL_ATLAS = new Color(30, 58, 138);
    private static final Color TEXTO_PRIMARIO = new Color(24, 24, 27);
    private static final Color TEXTO_SECUNDARIO = new Color(82, 82, 91);
    private static final Color BORDA_SUTIL = new Color(228, 228, 231);
    private static final Color FUNDO_SUTIL = new Color(244, 244, 245);

    private final OrdemServicoRepository ordemServicoRepository;
    private final SecurityChecks securityChecks;

    @Value("${atlas.portal.base-url:http://localhost:5173/acompanhar}")
    private String portalBaseUrl;

    public enum TipoDocumentoOs {
        ENTRADA("COMPROVANTE DE ENTRADA"),
        GARANTIA("TERMO DE GARANTIA");

        private final String titulo;

        TipoDocumentoOs(String titulo) {
            this.titulo = titulo;
        }

        public String getTitulo() {
            return titulo;
        }
    }

    @Transactional(readOnly = true)
    public byte[] gerarPdf(Long ordemServicoId, TipoDocumentoOs tipo) {
        Long empresaId = securityChecks.getEmpresaId();
        if (empresaId == null) {
            throw new AccessDeniedException("Geração de PDF da OS exige usuário vinculado a uma empresa.");
        }

        OrdemServico os = ordemServicoRepository.findParaPdfByIdAndEmpresaId(ordemServicoId, empresaId)
                .orElseThrow(() -> new OrdemServicoNaoEncontradaException(ordemServicoId));

        TipoDocumentoOs tipoFinal = tipo != null ? tipo : TipoDocumentoOs.ENTRADA;
        if (tipoFinal == TipoDocumentoOs.GARANTIA
                && os.getStatus() != StatusOrdemServico.CONCLUIDA
                && os.getStatus() != StatusOrdemServico.ENTREGUE) {
            throw new NegocioException("Termo de garantia só pode ser emitido para ordens concluídas ou entregues.");
        }
        String urlRastreio = portalBaseUrl.replaceAll("/+$", "") + "/" + os.getCodigoPublico();

        long inicioMs = System.currentTimeMillis();
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font fEmpresa = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, AZUL_ATLAS);
            Font fTipo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, TEXTO_PRIMARIO);
            Font fSecao = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, AZUL_ATLAS);
            Font fCorpo = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, TEXTO_PRIMARIO);
            Font fCorpoNegrito = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, TEXTO_PRIMARIO);
            Font fSuave = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, TEXTO_SECUNDARIO);

            // Cabeçalho
            PdfPTable cabecalho = new PdfPTable(new float[]{62f, 38f});
            cabecalho.setWidthPercentage(100);
            cabecalho.setSpacingAfter(12);

            PdfPCell celEsq = celulaSemBorda();
            celEsq.addElement(new Paragraph(textoOuTraco(os.getEmpresa().getNomeFantasia()), fEmpresa));
            celEsq.addElement(new Paragraph(
                    "CNPJ: " + textoOuTraco(os.getEmpresa().getCnpj())
                            + "  •  Tel: " + textoOuTraco(os.getEmpresa().getTelefone()), fSuave));

            PdfPCell celDir = celulaSemBorda();
            Paragraph pTipo = new Paragraph(tipoFinal.getTitulo(), fTipo);
            pTipo.setAlignment(Element.ALIGN_RIGHT);
            Paragraph pOs = new Paragraph("OS #" + os.getId() + " • " + os.getStatus().getDescricao(), fSecao);
            pOs.setAlignment(Element.ALIGN_RIGHT);
            Paragraph pData = new Paragraph("Emitido em: "
                    + (os.getCriadoEm() != null ? FORMATADOR_DATA_HORA.format(os.getCriadoEm()) : "—"), fSuave);
            pData.setAlignment(Element.ALIGN_RIGHT);
            celDir.addElement(pTipo);
            celDir.addElement(pOs);
            celDir.addElement(pData);

            cabecalho.addCell(celEsq);
            cabecalho.addCell(celDir);
            doc.add(cabecalho);

            // Cliente e Aparelho
            PdfPTable dadosGrid = new PdfPTable(new float[]{50f, 50f});
            dadosGrid.setWidthPercentage(100);
            dadosGrid.setSpacingAfter(12);

            PdfPCell cCliente = celulaCaixa();
            cCliente.addElement(new Paragraph("DADOS DO CLIENTE", fSecao));
            cCliente.addElement(new Paragraph(os.getCliente().getNome(), fCorpoNegrito));
            cCliente.addElement(new Paragraph("Telefone: " + textoOuTraco(os.getCliente().getTelefone()), fSuave));
            cCliente.addElement(new Paragraph("CPF/CNPJ: " + mascararDocumento(os.getCliente().getCpfCnpj()), fSuave));

            PdfPCell cAparelho = celulaCaixa();
            cAparelho.addElement(new Paragraph("DADOS DO APARELHO", fSecao));
            cAparelho.addElement(new Paragraph(
                    os.getAparelho().getMarca() + " " + os.getAparelho().getModelo(), fCorpoNegrito));
            cAparelho.addElement(new Paragraph("IMEI: " + textoOuTraco(os.getAparelho().getImei()), fSuave));
            cAparelho.addElement(new Paragraph("Código público: " + os.getCodigoPublico(), fSuave));

            dadosGrid.addCell(cCliente);
            dadosGrid.addCell(cAparelho);
            doc.add(dadosGrid);

            // Relato, Checklist e Laudo
            adicionarBlocoTexto(doc, "RELATO DO CLIENTE", os.getRelatoCliente(), fSecao, fCorpo);
            adicionarBlocoTexto(doc, "CHECKLIST DE ENTRADA", formatarChecklist(os.getChecklistEntrada()), fSecao, fSuave);
            adicionarBlocoTexto(doc, "DIAGNÓSTICO / LAUDO TÉCNICO",
                    os.getLaudoTecnico() != null && !os.getLaudoTecnico().isBlank()
                            ? os.getLaudoTecnico()
                            : "Aguardando diagnóstico técnico.",
                    fSecao, fCorpo);

            // Tabela de Valores
            PdfPTable valores = new PdfPTable(new float[]{25f, 25f, 25f, 25f});
            valores.setWidthPercentage(100);
            valores.setSpacingBefore(6);
            valores.setSpacingAfter(14);
            valores.addCell(celulaValor("Mão de Obra", formatarMoeda(os.getValorMaoDeObra()), fSuave, fCorpoNegrito));
            valores.addCell(celulaValor("Peças", formatarMoeda(os.getValorPecas()), fSuave, fCorpoNegrito));
            valores.addCell(celulaValor("Desconto", formatarMoeda(os.getValorDesconto()), fSuave, fCorpoNegrito));
            valores.addCell(celulaValor("Total", formatarMoeda(os.getValorTotal()), fSuave, fSecao));
            doc.add(valores);

            // Garantia + QR Code
            PdfPTable garantiaQr = new PdfPTable(new float[]{74f, 26f});
            garantiaQr.setWidthPercentage(100);
            garantiaQr.setSpacingAfter(28);

            PdfPCell cGarantia = celulaCaixa();
            cGarantia.addElement(new Paragraph("GARANTIA E ACOMPANHAMENTO ONLINE", fSecao));
            cGarantia.addElement(new Paragraph(formatarGarantia(os), fCorpo));
            Paragraph pUrl = new Paragraph("Acompanhe pelo QR Code ou acesse: " + urlRastreio, fSuave);
            pUrl.setSpacingBefore(6);
            cGarantia.addElement(pUrl);

            PdfPCell cQr = celulaCaixa();
            cQr.setHorizontalAlignment(Element.ALIGN_CENTER);
            cQr.setVerticalAlignment(Element.ALIGN_MIDDLE);
            Image qrImage = Image.getInstance(gerarQrCodePng(urlRastreio));
            qrImage.scaleToFit(96, 96);
            qrImage.setAlignment(Element.ALIGN_CENTER);
            cQr.addElement(qrImage);

            garantiaQr.addCell(cGarantia);
            garantiaQr.addCell(cQr);
            doc.add(garantiaQr);

            // Assinaturas
            PdfPTable assinaturas = new PdfPTable(new float[]{45f, 10f, 45f});
            assinaturas.setWidthPercentage(100);
            assinaturas.setSpacingBefore(18);
            assinaturas.addCell(celulaAssinatura("Assinatura do Cliente", fSuave));
            assinaturas.addCell(celulaSemBorda());
            assinaturas.addCell(celulaAssinatura("Responsável pela Assistência", fSuave));
            doc.add(assinaturas);

            Paragraph rodape = new Paragraph("Documento gerado eletronicamente pelo Atlas OS", fSuave);
            rodape.setAlignment(Element.ALIGN_CENTER);
            rodape.setSpacingBefore(18);
            doc.add(rodape);

            doc.close();
            byte[] pdf = out.toByteArray();
            log.info("PDF de OS gerado: osId={} tipo={} empresaId={} bytes={} duracaoMs={}",
                    ordemServicoId, tipoFinal, empresaId, pdf.length, System.currentTimeMillis() - inicioMs);
            return pdf;
        } catch (Exception ex) {
            throw new IllegalStateException("Falha ao gerar PDF da ordem de serviço #" + ordemServicoId, ex);
        }
    }

    private void adicionarBlocoTexto(Document doc, String titulo, String conteudo, Font fSecao, Font fCorpo) {
        Paragraph pTitulo = new Paragraph(titulo, fSecao);
        pTitulo.setSpacingBefore(4);
        pTitulo.setSpacingAfter(2);
        doc.add(pTitulo);

        Paragraph pTexto = new Paragraph(conteudo, fCorpo);
        pTexto.setSpacingAfter(8);
        doc.add(pTexto);
    }

    private PdfPCell celulaSemBorda() {
        PdfPCell c = new PdfPCell();
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(2);
        return c;
    }

    private PdfPCell celulaCaixa() {
        PdfPCell c = new PdfPCell();
        c.setBorderColor(BORDA_SUTIL);
        c.setBorderWidth(0.8f);
        c.setPadding(8);
        return c;
    }

    private PdfPCell celulaValor(String rotulo, String valor, Font fRotulo, Font fValor) {
        PdfPCell c = new PdfPCell();
        c.setBackgroundColor(FUNDO_SUTIL);
        c.setBorderColor(BORDA_SUTIL);
        c.setPadding(7);
        c.addElement(new Paragraph(rotulo, fRotulo));
        c.addElement(new Paragraph(valor, fValor));
        return c;
    }

    private PdfPCell celulaAssinatura(String rotulo, Font fSuave) {
        PdfPCell c = new PdfPCell(new Phrase(rotulo, fSuave));
        c.setBorder(Rectangle.TOP);
        c.setBorderColorTop(TEXTO_SECUNDARIO);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setPaddingTop(6);
        return c;
    }

    private byte[] gerarQrCodePng(String conteudo) throws Exception {
        QRCodeWriter writer = new QRCodeWriter();
        BitMatrix matrix = writer.encode(conteudo, BarcodeFormat.QR_CODE, 220, 220);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matrix, "PNG", out);
        return out.toByteArray();
    }

    private String formatarChecklist(ChecklistEntrada c) {
        if (c == null) {
            return "Checklist não preenchido.";
        }
        StringBuilder sb = new StringBuilder(String.format(
                "Liga: %s  |  Tela quebrada: %s  |  Carregador: %s  |  Chip: %s",
                c.isLiga() ? "Sim" : "Não",
                c.isTelaQuebrada() ? "Sim" : "Não",
                c.isCarregadorIncluso() ? "Sim" : "Não",
                c.isChipIncluso() ? "Sim" : "Não"
        ));
        adicionarItemChecklist(sb, "Som", c.getSomAltoFalante());
        adicionarItemChecklist(sb, "Microfone", c.getMicrofone());
        adicionarItemChecklist(sb, "Conector carga", c.getConectorCarga());
        adicionarItemChecklist(sb, "Lanterna", c.getLanternaFlash());
        adicionarItemChecklist(sb, "Câm. frontal", c.getCameraFrontal());
        adicionarItemChecklist(sb, "Câm. traseira", c.getCameraTraseira());
        adicionarItemChecklist(sb, "Biometria", c.getBiometriaFaceId());
        adicionarItemChecklist(sb, "Wi-Fi/Sinal", c.getWifiSinal());
        adicionarItemChecklist(sb, "Botões", c.getBotoesFisicos());
        if (c.getObservacoesChecklist() != null && !c.getObservacoesChecklist().isBlank()) {
            sb.append("  |  Obs.: ").append(c.getObservacoesChecklist());
        }
        return sb.toString();
    }

    private void adicionarItemChecklist(
            StringBuilder sb,
            String rotulo,
            com.atlasos.atlas_os_backend.domain.model.StatusItemChecklist status
    ) {
        if (status != null) {
            sb.append("  |  ").append(rotulo).append(": ").append(status.getDescricao());
        }
    }

    private String formatarGarantia(OrdemServico os) {
        if (os.getGarantiaDias() == null || os.getGarantiaDias() <= 0) {
            return "Prazo de garantia será definido na conclusão do serviço (não cobre danos físicos ou líquidos).";
        }
        OffsetDateTime garantiaAte = os.calcularGarantiaAte();
        String dataLimite = garantiaAte != null ? " (válida até " + FORMATADOR_DATA.format(garantiaAte) + ")" : "";
        return "Garantia de " + os.getGarantiaDias() + " dias" + dataLimite
                + " sobre o serviço executado e peças substituídas. Não cobre quedas, oxidação ou abertura por terceiros.";
    }

    private String formatarMoeda(BigDecimal valor) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(PT_BR);
        return nf.format(valor != null ? valor : BigDecimal.ZERO);
    }

    private String textoOuTraco(String valor) {
        return valor != null && !valor.isBlank() ? valor : "—";
    }

    private String mascararDocumento(String documento) {
        if (documento == null || documento.isBlank()) {
            return "—";
        }
        String digitos = documento.replaceAll("\\D", "");
        if (digitos.length() == 11) {
            return "***." + digitos.substring(3, 6) + "." + digitos.substring(6, 9) + "-**";
        }
        return documento;
    }
}
