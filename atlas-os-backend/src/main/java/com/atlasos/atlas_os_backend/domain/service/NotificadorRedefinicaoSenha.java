package com.atlasos.atlas_os_backend.domain.service;

import java.time.OffsetDateTime;

public interface NotificadorRedefinicaoSenha {

    void notificar(Long usuarioId, String emailDestino, String tokenPuro, OffsetDateTime expiraEm);
}
