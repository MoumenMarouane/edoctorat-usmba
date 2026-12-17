package org.example.edoctora.security;

import org.springframework.security.crypto.password.PasswordEncoder;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.GeneralSecurityException;
import java.util.Base64;

public class DjangoPbkdf2PasswordEncoder implements PasswordEncoder {
    private static final String ALGORITHM = "pbkdf2_sha256";
    private static final int KEY_LENGTH_BITS = 256;
    private static final char[] SALT_CHARACTERS =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".toCharArray();

    private final int iterations;
    private final SecureRandom secureRandom = new SecureRandom();

    public DjangoPbkdf2PasswordEncoder(int iterations) {
        if (iterations < 1) {
            throw new IllegalArgumentException("Le nombre d’itérations doit être positif.");
        }
        this.iterations = iterations;
    }

    @Override
    public String encode(CharSequence rawPassword) {
        String salt = createSalt();
        byte[] digest = derive(rawPassword, salt, iterations);
        return ALGORITHM + "$" + iterations + "$" + salt + "$"
                + Base64.getEncoder().encodeToString(digest);
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        String[] parts = encodedPassword.split("\\$", -1);
        if (parts.length != 4 || !ALGORITHM.equals(parts[0])) {
            return false;
        }

        try {
            int storedIterations = Integer.parseInt(parts[1]);
            if (storedIterations < 1 || storedIterations > 2_000_000) {
                return false;
            }
            byte[] expected = Base64.getDecoder().decode(parts[3]);
            byte[] actual = derive(rawPassword, parts[2], storedIterations);
            return MessageDigest.isEqual(expected, actual);
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private String createSalt() {
        StringBuilder salt = new StringBuilder(12);
        for (int index = 0; index < 12; index++) {
            salt.append(SALT_CHARACTERS[secureRandom.nextInt(SALT_CHARACTERS.length)]);
        }
        return salt.toString();
    }

    private byte[] derive(CharSequence password, String salt, int rounds) {
        byte[] passwordBytes = password.toString().getBytes(StandardCharsets.UTF_8);
        byte[] saltBytes = salt.getBytes(StandardCharsets.UTF_8);
        byte[] derived = new byte[KEY_LENGTH_BITS / 8];
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(passwordBytes, "HmacSHA256"));

            int blockCount = (derived.length + mac.getMacLength() - 1) / mac.getMacLength();
            int outputOffset = 0;
            for (int block = 1; block <= blockCount; block++) {
                byte[] blockInput = ByteBuffer.allocate(saltBytes.length + Integer.BYTES)
                        .put(saltBytes)
                        .putInt(block)
                        .array();
                byte[] value = mac.doFinal(blockInput);
                byte[] accumulated = value.clone();
                for (int iteration = 1; iteration < rounds; iteration++) {
                    value = mac.doFinal(value);
                    for (int index = 0; index < accumulated.length; index++) {
                        accumulated[index] ^= value[index];
                    }
                }
                int bytesToCopy = Math.min(accumulated.length, derived.length - outputOffset);
                System.arraycopy(accumulated, 0, derived, outputOffset, bytesToCopy);
                outputOffset += bytesToCopy;
            }
            return derived;
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Le hachage du mot de passe a échoué.", exception);
        } finally {
            java.util.Arrays.fill(passwordBytes, (byte) 0);
        }
    }
}
