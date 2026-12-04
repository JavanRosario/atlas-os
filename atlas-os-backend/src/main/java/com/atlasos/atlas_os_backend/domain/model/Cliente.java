package com.atlasos.atlas_os_backend.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.OffsetDateTime;

@Entity
@Table(name = "cliente")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @ToString.Include
    @Column(name = "cd_cliente")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Column(name = "nm_nome", nullable = false, length = 155)
    private String nome;

    @Column(name = "nm_cpf_cnpj", length = 14)
    private String cpfCnpj;

    @Column(name = "nm_telefone", nullable = false, length = 20)
    private String telefone;

    @Column(name = "nm_email", length = 255)
    private String email;

    @Column(name = "nm_observacoes", length = 500)
    private String observacoes;

    @Embedded
    private EnderecoCliente endereco;

    @Column(name = "nr_avaliacao_geral")
    private Integer avaliacaoGeral;

    @Column(name = "nm_observacao_avaliacao", length = 500)
    private String observacaoAvaliacao;

    @CreatedDate
    @Column(name = "dt_criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @LastModifiedDate
    @Column(name = "dt_atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    @CreatedBy
    @Column(name = "nm_criado_por", length = 100, updatable = false)
    private String criadoPor;

    @LastModifiedBy
    @Column(name = "nm_atualizado_por", length = 100)
    private String atualizadoPor;
}
