package com.atlasos.atlas_os_backend.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Entity
@Data
public class Cidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cd_cidade")
    private Long id;

    private String nome;

    @ManyToOne
    @NotNull
    @JoinColumn(name = "estado_id")
    private Estado estado;
}
