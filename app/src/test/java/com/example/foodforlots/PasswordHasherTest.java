package com.example.foodforlots;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.example.foodforlots.util.PasswordHasher;

import org.junit.Test;

public class PasswordHasherTest {
    @Test
    public void hashCanBeVerifiedButDoesNotExposeThePassword() {
        String password = "a-good-password";
        String hash = PasswordHasher.hash(password);

        assertTrue(PasswordHasher.isHashed(hash));
        assertNotEquals(password, hash);
        assertTrue(PasswordHasher.verify(password, hash));
        assertFalse(PasswordHasher.verify("wrong-password", hash));
    }
}
