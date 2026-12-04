package com.atlasos.atlas_os_backend.domain.model.comum;

import java.security.SecureRandom;
import java.util.UUID;

/**
 * Gerador de identificadores públicos UUID v7 (RFC 9562), ordenáveis cronologicamente
 * para preservar a localidade de índices B-Tree no PostgreSQL.
 */
public final class IdGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private IdGenerator() {
    }

    public static UUID gerarUuidV7() {
        long timestampMs = System.currentTimeMillis();
        byte[] randomBytes = new byte[10];
        RANDOM.nextBytes(randomBytes);

        long mostSigBits = (timestampMs & 0xFFFFFFFFFFFFL) << 16;
        mostSigBits |= 0x7000L; // Versão 7
        mostSigBits |= ((randomBytes[0] & 0x0FL) << 8) | (randomBytes[1] & 0xFFL);

        long leastSigBits = ((randomBytes[2] & 0x3FL) | 0x80L) << 56; // Variante RFC 4122
        for (int i = 3; i < 10; i++) {
            leastSigBits |= (randomBytes[i] & 0xFFL) << ((9 - i) * 8);
        }

        return new UUID(mostSigBits, leastSigBits);
    }
}
