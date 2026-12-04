package com.atlasos.atlas_os_backend.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChecklistEntrada {

    @Column(name = "bo_liga", nullable = false)
    private boolean liga;

    @Column(name = "bo_tela_quebrada", nullable = false)
    private boolean telaQuebrada;

    @Column(name = "bo_carregador_incluso", nullable = false)
    private boolean carregadorIncluso;

    @Column(name = "bo_chip_incluso", nullable = false)
    private boolean chipIncluso;

    @Column(name = "nm_observacoes_checklist", length = 500)
    private String observacoesChecklist;

    @Enumerated(EnumType.STRING)
    @Column(name = "tp_chk_som", length = 15)
    private StatusItemChecklist somAltoFalante;

    @Enumerated(EnumType.STRING)
    @Column(name = "tp_chk_microfone", length = 15)
    private StatusItemChecklist microfone;

    @Enumerated(EnumType.STRING)
    @Column(name = "tp_chk_conector_carga", length = 15)
    private StatusItemChecklist conectorCarga;

    @Enumerated(EnumType.STRING)
    @Column(name = "tp_chk_lanterna", length = 15)
    private StatusItemChecklist lanternaFlash;

    @Enumerated(EnumType.STRING)
    @Column(name = "tp_chk_camera_frontal", length = 15)
    private StatusItemChecklist cameraFrontal;

    @Enumerated(EnumType.STRING)
    @Column(name = "tp_chk_camera_traseira", length = 15)
    private StatusItemChecklist cameraTraseira;

    @Enumerated(EnumType.STRING)
    @Column(name = "tp_chk_biometria", length = 15)
    private StatusItemChecklist biometriaFaceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "tp_chk_wifi_sinal", length = 15)
    private StatusItemChecklist wifiSinal;

    @Enumerated(EnumType.STRING)
    @Column(name = "tp_chk_botoes_fisicos", length = 15)
    private StatusItemChecklist botoesFisicos;

    public ChecklistEntrada(
            boolean liga,
            boolean telaQuebrada,
            boolean carregadorIncluso,
            boolean chipIncluso,
            String observacoesChecklist
    ) {
        this(liga, telaQuebrada, carregadorIncluso, chipIncluso, observacoesChecklist,
                null, null, null, null, null, null, null, null, null);
    }
}
