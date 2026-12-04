package com.atlasos.atlas_os_backend.infrastructure.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("JwtProperties")
class JwtPropertiesTest {

    private static final String CHAVE_VALIDA = "chave-secreta-valida-com-mais-de-32-bytes-para-hs256";

    @Test
    @DisplayName("deve criar configuracao valida com valores padrao quando opcionais forem nulos")
    void deveCriarConfiguracaoValida() {
        JwtProperties props = new JwtProperties(null, CHAVE_VALIDA, null, null, null);

        assertThat(props.issuer()).isEqualTo("atlas-os-api");
        assertThat(props.accessTokenExpiration()).isEqualTo(Duration.ofMinutes(15));
        assertThat(props.refreshTokenExpiration()).isEqualTo(Duration.ofDays(7));
        assertThat(props.resetTokenExpiration()).isEqualTo(Duration.ofMinutes(30));
    }

    @Test
    @DisplayName("deve falhar quando secretKey estiver vazia ou menor que 32 bytes")
    void deveFalharComChaveInvalida() {
        assertThatThrownBy(() -> new JwtProperties("atlas", "", Duration.ofMinutes(15), Duration.ofDays(7), Duration.ofMinutes(30)))
                .isInstanceOf(IllegalStateException.class);

        assertThatThrownBy(() -> new JwtProperties("atlas", "chave-curta", Duration.ofMinutes(15), Duration.ofDays(7), Duration.ofMinutes(30)))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("deve falhar quando expiracoes forem zero ou negativas")
    void deveFalharComExpiracoesInvalidas() {
        assertThatThrownBy(() -> new JwtProperties("atlas", CHAVE_VALIDA, Duration.ZERO, Duration.ofDays(7), Duration.ofMinutes(30)))
                .isInstanceOf(IllegalStateException.class);

        assertThatThrownBy(() -> new JwtProperties("atlas", CHAVE_VALIDA, Duration.ofMinutes(15), Duration.ofSeconds(-1), Duration.ofMinutes(30)))
                .isInstanceOf(IllegalStateException.class);

        assertThatThrownBy(() -> new JwtProperties("atlas", CHAVE_VALIDA, Duration.ofMinutes(15), Duration.ofDays(7), Duration.ZERO))
                .isInstanceOf(IllegalStateException.class);
    }
}
