package com.atlasos.atlas_os_backend.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum StatusItemChecklist {

    OK("OK"),
    DEFEITO("Defeito"),
    NAO_TESTADO("Não testado");

    private final String descricao;
}
