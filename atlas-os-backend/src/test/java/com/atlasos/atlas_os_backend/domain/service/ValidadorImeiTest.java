package com.atlasos.atlas_os_backend.domain.service;

import com.atlasos.atlas_os_backend.domain.exception.NegocioException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("ValidadorImei — Normalização e Algoritmo de Luhn")
class ValidadorImeiTest {

    private static final String IMEI_VALIDO = "356938035643809";

    @Test
    @DisplayName("deve aceitar IMEI válido de 15 dígitos")
    void deveAceitarImeiValido() {
        assertThat(ValidadorImei.ehValidoLuhn(IMEI_VALIDO)).isTrue();
        assertThat(ValidadorImei.validarOuFalhar(IMEI_VALIDO)).isEqualTo(IMEI_VALIDO);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "356938-03-564380-9",
            "356938 03 564380 9",
            "356938.03.564380.9",
            "  356938-03 564380.9  "
    })
    @DisplayName("deve normalizar e validar IMEI formatado com hífens, espaços ou pontos")
    void deveNormalizarEValidarImeiFormatado(String imeiFormatado) {
        assertThat(ValidadorImei.normalizar(imeiFormatado)).isEqualTo(IMEI_VALIDO);
        assertThat(ValidadorImei.ehValidoLuhn(imeiFormatado)).isTrue();
        assertThat(ValidadorImei.validarOuFalhar(imeiFormatado)).isEqualTo(IMEI_VALIDO);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "356938035643800",
            "12345678901234",
            "3569380356438091",
            "35693803564380A",
            "abcdefghijklmno"
    })
    @DisplayName("deve rejeitar IMEI com dígito verificador inválido, tamanho diferente de 15 ou letras")
    void deveRejeitarImeiInvalido(String imeiInvalido) {
        assertThat(ValidadorImei.ehValidoLuhn(imeiInvalido)).isFalse();
        assertThatThrownBy(() -> ValidadorImei.validarOuFalhar(imeiInvalido))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("IMEI inválido");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    @DisplayName("deve retornar null em normalizar e validarOuFalhar quando IMEI for nulo ou em branco")
    void deveRetornarNullQuandoNuloOuEmBranco(String imeiVazio) {
        assertThat(ValidadorImei.normalizar(imeiVazio)).isNull();
        assertThat(ValidadorImei.ehValidoLuhn(imeiVazio)).isFalse();
        assertThat(ValidadorImei.validarOuFalhar(imeiVazio)).isNull();
    }
}
