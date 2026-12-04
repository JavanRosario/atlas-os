package com.atlasos.atlas_os_backend.infrastructure.security;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

@Component
public class VerificationTokenHasher {

    private static final int ENTROPIA_BYTES = 32;
    private static final String ALGORITMO_HASH = "SHA-256";

    private final SecureRandom secureRandom = new SecureRandom();

    public String gerarTokenSeguro() {
        byte[] bytes = new byte[ENTROPIA_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public String hash(String tokenPuro) {
        if (tokenPuro == null || tokenPuro.isBlank()) {
            throw new IllegalArgumentException("Token não pode ser nulo ou vazio.");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITMO_HASH);
            byte[] hashBytes = digest.digest(tokenPuro.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo de hash SHA-256 indisponível na JVM.", e);
        }
    }

    public boolean corresponde(String tokenPuro, String hashEsperado) {
        if (tokenPuro == null || tokenPuro.isBlank() || hashEsperado == null || hashEsperado.isBlank()) {
            return false;
        }
        byte[] calculado = hash(tokenPuro).getBytes(StandardCharsets.UTF_8);
        byte[] esperado = hashEsperado.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(calculado, esperado);
    }
}
