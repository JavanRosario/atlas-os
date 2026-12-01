package com.atlasos.atlas_os_backend.domain.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Estado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "estado_id")
    private Long id;

    @Column(nullable = false)
    private String nome;
}
