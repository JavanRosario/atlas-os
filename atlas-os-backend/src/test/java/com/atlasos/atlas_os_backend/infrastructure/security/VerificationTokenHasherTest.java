package com.atlasos.atlas_os_backend.infrastructure.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("VerificationTokenHasher")
class VerificationTokenHasherTest {

    private final VerificationTokenHasher hasher = new VerificationTokenHasher();

    @Test
    @DisplayName("deve gerar tokens seguros unicos e com alta entropia")
    void deveGerarTokensSegurosUnicos() {
        String token1 = hasher.gerarTokenSeguro();
        String token2 = hasher.gerarTokenSeguro();

        assertThat(token1).isNotBlank().hasSizeGreaterThanOrEqualTo(43);
        assertThat(token2).isNotBlank().isNotEqualTo(token1);
    }

    @Test
    @DisplayName("deve calcular hash SHA-256 deterministico de 64 caracteres hexadecimais")
    void deveCalcularHashSha256Deterministico() {
        String token = "token-teste-atlas-os";

        String hash1 = hasher.hash(token);
        String hash2 = hasher.hash(token);

        assertThat(hash1)
                .hasSize(64)
                .matches("^[0-9a-f]{64}$")
                .isEqualTo(hash2)
                .isNotEqualTo(token);
    }

    @Test
    @DisplayName("deve rejeitar token nulo ou vazio ao calcular hash")
    void deveRejeitarTokenNuloOuVazio() {
        assertThatThrownBy(() -> hasher.hash(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> hasher.hash("   ")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("deve validar correspondencia em tempo constante corretamente")
    void deveValidarCorrespondencia() {
        String token = hasher.gerarTokenSeguro();
        String hash = hasher.hash(token);

        assertThat(hasher.corresponde(token, hash)).isTrue();
        assertThat(hasher.corresponde("token-errado", hash)).isFalse();
        assertThat(hasher.corresponde(null, hash)).isFalse();
        assertThat(hasher.corresponde(token, null)).isFalse();
    }
}
