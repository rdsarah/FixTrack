package com.example.fixtrack_final

import com.example.fixtrack_final.security.PasswordHasher
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    private val passwordHasher = PasswordHasher()

    @Test
    fun hashPassword_generatesSaltedHash() {
        val password = "SecurePassword123!"
        val hash1 = passwordHasher.hashPassword(password)
        val hash2 = passwordHasher.hashPassword(password)

        assertNotEquals(hash1, hash2)
        assertNotEquals(password, hash1)
    }

    @Test
    fun verifyPassword_returnsTrueForCorrectPassword() {
        val password = "MySecretPassword"
        val hash = passwordHasher.hashPassword(password)

        assertTrue(passwordHasher.verifyPassword(password, hash))
    }

    @Test
    fun verifyPassword_returnsFalseForIncorrectPassword() {
        val password = "MySecretPassword"
        val hash = passwordHasher.hashPassword(password)

        assertFalse(passwordHasher.verifyPassword("WrongPassword", hash))
    }
}
