package com.atlasos.atlas_os_backend.domain.service;

import com.atlasos.atlas_os_backend.domain.exception.NegocioException;

import java.util.regex.Pattern;

public final class ValidadorImei {

    private static final Pattern SEPARADORES = Pattern.compile("[\\s\\p{Z}\\uFEFF.-]+");
    private static final Pattern QUINZE_DIGITOS = Pattern.compile("^[0-9]{15}$");

    private ValidadorImei() {
    }

    public static String normalizar(String imeiBruto) {
        if (imeiBruto == null) {
            return null;
        }
        String limpo = SEPARADORES.matcher(imeiBruto).replaceAll("");
        return limpo.isEmpty() ? null : limpo;
    }

    public static boolean ehValidoLuhn(String imeiBruto) {
        String imei = normalizar(imeiBruto);
        if (imei == null || !QUINZE_DIGITOS.matcher(imei).matches()) {
            return false;
        }
        int soma = 0;
        for (int i = 0; i < 15; i++) {
            int digito = imei.charAt(i) - '0';
            if (i % 2 == 1) {
                digito *= 2;
                if (digito > 9) {
                    digito -= 9;
                }
            }
            soma += digito;
        }
        return soma % 10 == 0;
    }

    public static String validarOuFalhar(String imeiBruto) {
        String imei = normalizar(imeiBruto);
        if (imei == null) {
            return null;
        }
        if (!ehValidoLuhn(imei)) {
            throw new NegocioException("IMEI inválido: informe 15 dígitos numéricos válidos pelo algoritmo de Luhn.");
        }
        return imei;
    }
}
