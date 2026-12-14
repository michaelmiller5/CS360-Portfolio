package com.example.inventoryappmiller.security;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

// Unit tests for password hashing and verification.
public class PasswordHasherTest {

    @Test
    public void correctPasswordVerifies() {
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hash("CorrectHorse9", salt);
        assertTrue(PasswordHasher.verify("CorrectHorse9", salt, hash));
    }

    @Test
    public void wrongPasswordFails() {
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hash("CorrectHorse9", salt);
        assertFalse(PasswordHasher.verify("correcthorse9", salt, hash));
        assertFalse(PasswordHasher.verify("", salt, hash));
    }

    @Test
    public void hashIsNotThePlainPassword() {
        String salt = PasswordHasher.generateSalt();
        assertNotEquals("CorrectHorse9", PasswordHasher.hash("CorrectHorse9", salt));
    }

    @Test
    public void sameSaltGivesSameHash() {
        String salt = PasswordHasher.generateSalt();
        assertEquals(PasswordHasher.hash("pass1234", salt), PasswordHasher.hash("pass1234", salt));
    }

    @Test
    public void differentSaltsGiveDifferentHashes() {
        // Two users with the same password must not end up with the same hash.
        String saltA = PasswordHasher.generateSalt();
        String saltB = PasswordHasher.generateSalt();
        assertNotEquals(saltA, saltB);
        assertNotEquals(PasswordHasher.hash("pass1234", saltA),
                PasswordHasher.hash("pass1234", saltB));
    }

    @Test
    public void nullInputsDoNotVerify() {
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hash("pass1234", salt);
        assertFalse(PasswordHasher.verify(null, salt, hash));
        assertFalse(PasswordHasher.verify("pass1234", null, hash));
        assertFalse(PasswordHasher.verify("pass1234", salt, null));
    }
}
