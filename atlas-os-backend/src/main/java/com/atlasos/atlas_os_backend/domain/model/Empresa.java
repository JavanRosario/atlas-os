package com.atlasos.atlas_os_backend.domain.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;

import java.time.Instant;

@Entity
@Data
@Getter
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cd_empresa")
    private Long id;

    @Column(name = "nm_nome_fantasia")
    private String nomeFantasia;

    @Column(name = "nm_cnpj")
    private String cnpj;

    @Column(name = "nm_telefone")
    private String telefone;

    @Column(name = "bo_assinatura")
    private boolean statusAssinatura;

    @Column(name = "dt_validade")
    private Instant validade;
}
