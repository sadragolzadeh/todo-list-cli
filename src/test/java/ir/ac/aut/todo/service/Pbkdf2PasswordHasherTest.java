package ir.ac.aut.todo.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.ac.aut.todo.model.PasswordHash;
import ir.ac.aut.todo.model.RawPassword;

import org.junit.jupiter.api.Test;

class Pbkdf2PasswordHasherTest {
    private final PasswordHasher hasher = new Pbkdf2PasswordHasher();

    @Test
    void matchesOnlyTheOriginalPassword() {
        PasswordHash hash = hasher.hash(RawPassword.of("رمز-عبور-۱"));

        assertFalse(hash.value().contains("رمز-عبور-۱"));
        assertTrue(hasher.matches("رمز-عبور-۱", hash));
        assertFalse(hasher.matches("رمز-عبور-۲", hash));
        assertFalse(hasher.matches("", hash));
    }

    @Test
    void samePasswordGetsADifferentHashEachTime() {
        RawPassword password = RawPassword.of("password-1");

        assertNotEquals(hasher.hash(password), hasher.hash(password));
    }
}
