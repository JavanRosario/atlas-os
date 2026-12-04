package com.atlasos.atlas_os_backend.domain.model.cliente;

import com.atlasos.atlas_os_backend.domain.model.celular.Celular;
import com.atlasos.atlas_os_backend.domain.model.empresa.Empresa;
import jakarta.persistence.Column;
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
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.OffsetDateTime;

@Entity
@Table(name = "aparelho")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class Aparelho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @ToString.Include
    @Column(name = "cd_aparelho")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "celular_id")
    private Celular celularCatalogo;

    @Column(name = "nm_marca", nullable = false, length = 100)
    private String marca;

    @Column(name = "nm_modelo", nullable = false, length = 155)
    private String modelo;

    @Column(name = "nm_imei", length = 30)
    private String imei;

    @Column(name = "nm_numero_serie", length = 60)
    private String numeroSerie;

    @Column(name = "nm_cor", length = 50)
    private String cor;

    @Column(name = "nm_observacoes", length = 500)
    private String observacoes;

    @CreatedDate
    @Column(name = "dt_criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @LastModifiedDate
    @Column(name = "dt_atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;
}
