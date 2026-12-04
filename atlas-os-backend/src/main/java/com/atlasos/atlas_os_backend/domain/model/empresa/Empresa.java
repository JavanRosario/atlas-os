package com.atlasos.atlas_os_backend.domain.model.empresa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "empresa")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(of = {"id", "nomeFantasia"})
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "cd_empresa")
    private Long id;

    @Column(name = "nm_nome_fantasia", length = 155)
    private String nomeFantasia;

    @Column(name = "nm_cnpj", unique = true, length = 14)
    private String cnpj;

    @Column(name = "nm_telefone", length = 20)
    private String telefone;

    @Column(name = "nm_logo_url", length = 500)
    private String logoUrl;

    @Column(name = "bo_assinatura")
    private boolean statusAssinatura;

    @Column(name = "dt_validade", nullable = false)
    private Instant validade;

    /**
     * Avalia se a assinatura está habilitada e vigente usando fronteira estritamente exclusiva em UTC
     * ({@code validade.isAfter(agoraUtc)}): quando {@code validade} for igual a {@code agoraUtc},
     * a assinatura já é considerada expirada ({@code false}).
     *
     * @param agoraUtc instante de referência em UTC; não pode ser nulo
     * @return {@code true} somente se {@code statusAssinatura} for verdadeiro e {@code validade > agoraUtc}
     * @throws NullPointerException se {@code agoraUtc} for nulo
     */
    public boolean isAssinaturaAtiva(Instant agoraUtc) {
        Objects.requireNonNull(agoraUtc, "Instante de referência em UTC é obrigatório.");
        return this.statusAssinatura && this.validade != null && this.validade.isAfter(agoraUtc);
    }
}
