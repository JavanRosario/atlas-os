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

import java.time.Instant;

@Entity
@Table(name = "empresa")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "cd_empresa")
    private Long id;

    @Column(name = "nm_nome_fantasia", length = 155)
    private String nomeFantasia;

    @Column(name = "nm_cnpj", length = 14)
    private String cnpj;

    @Column(name = "nm_telefone", length = 9)
    private String telefone;

    @Column(name = "bo_assinatura")
    private boolean statusAssinatura;

    @Column(name = "dt_validade", nullable = false)
    private Instant validade;
}
