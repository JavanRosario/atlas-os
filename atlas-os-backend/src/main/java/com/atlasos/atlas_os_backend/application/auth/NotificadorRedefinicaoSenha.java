package com.atlasos.atlas_os_backend.application.auth;

import java.time.OffsetDateTime;

public interface NotificadorRedefinicaoSenha {

    void notificar(Long usuarioId, String emailDestino, String tokenPuro, OffsetDateTime expiraEm);
}
