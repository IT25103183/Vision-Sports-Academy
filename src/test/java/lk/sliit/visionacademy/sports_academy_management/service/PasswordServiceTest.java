package lk.sliit.visionacademy.sports_academy_management.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordServiceTest {
    private final PasswordService passwords = new PasswordService();

    @Test
    void encodesAndVerifiesPasswordWithoutStoringPlaintext() {
        String encoded = passwords.encode("a-secure-test-password");
        assertNotEquals("a-secure-test-password", encoded);
        assertTrue(passwords.matches("a-secure-test-password", encoded));
        assertFalse(passwords.matches("wrong-password", encoded));
    }

    @Test
    void rejectsMissingOrShortPasswords() {
        assertThrows(IllegalArgumentException.class, () -> passwords.encode("short"));
        assertThrows(IllegalArgumentException.class, () -> passwords.encode(null));
    }
}
