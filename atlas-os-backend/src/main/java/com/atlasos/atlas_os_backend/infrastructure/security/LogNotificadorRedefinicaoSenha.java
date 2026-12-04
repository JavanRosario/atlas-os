package com.atlasos.atlas_os_backend.infrastructure.security;

import com.atlasos.atlas_os_backend.application.auth.NotificadorRedefinicaoSenha;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Slf4j
@Component
public class LogNotificadorRedefinicaoSenha implements NotificadorRedefinicaoSenha {

    @Override
    public void notificar(Long usuarioId, String emailDestino, String tokenPuro, OffsetDateTime expiraEm) {
        log.info("Solicitação de redefinição de senha gerada para usuarioId={} com expiração em {}", usuarioId, expiraEm);
    }
}
