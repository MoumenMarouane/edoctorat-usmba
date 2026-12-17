package org.example.edoctora.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DjangoPbkdf2PasswordEncoderTest {
    private final DjangoPbkdf2PasswordEncoder encoder = new DjangoPbkdf2PasswordEncoder(10);

    @Test
    void matchesDjangoPbkdf2Sha256Hash() {
        String djangoHash = "pbkdf2_sha256$10$salt123$dnVP5fEOtckoxkoyhWAlg4WWsQKB0aVxQnYvpaITdPw=";

        assertTrue(encoder.matches("eDoctorat-Test", djangoHash));
        assertFalse(encoder.matches("wrong-password", djangoHash));
    }

    @Test
    void encodedPasswordsCanBeVerifiedAndUseDjangoFormat() {
        String encoded = encoder.encode("eDoctorat-Test");

        assertTrue(encoded.startsWith("pbkdf2_sha256$10$"));
        assertTrue(encoder.matches("eDoctorat-Test", encoded));
    }

    @Test
    void rejectsUnreasonableStoredIterationCounts() {
        String hash = "pbkdf2_sha256$2000001$salt$invalid";

        assertFalse(encoder.matches("password", hash));
    }
}
