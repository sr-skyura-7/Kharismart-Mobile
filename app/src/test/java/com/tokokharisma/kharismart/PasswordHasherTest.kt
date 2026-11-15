package com.tokokharisma.kharismart

import com.tokokharisma.kharismart.utils.security.PasswordHasher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    @Test
    fun `hashPin generates valid salt and hash format`() {
        val pin = "123456"
        val hash = PasswordHasher.hashPin(pin)

        val parts = hash.split(":")
        assertEquals("Hash must contain exactly two parts (salt:hash)", 2, parts.size)
        assertEquals("Salt hex must be 32 characters (16 bytes)", 32, parts[0].length)
        assertEquals("Hash hex must be 64 characters (32 bytes / 256 bits)", 64, parts[1].length)
    }

    @Test
    fun `verifyPin returns true for correct PIN`() {
        val pin = "654321"
        val hash = PasswordHasher.hashPin(pin)

        val isValid = PasswordHasher.verifyPin(pin, hash)
        assertTrue("Verification should succeed for matching PIN", isValid)
    }

    @Test
    fun `verifyPin returns false for incorrect PIN`() {
        val pin = "112233"
        val hash = PasswordHasher.hashPin(pin)

        val isValid = PasswordHasher.verifyPin("999999", hash)
        assertFalse("Verification should fail for non-matching PIN", isValid)
    }

    @Test
    fun `two hashes for same PIN produce different salts but both verify`() {
        val pin = "1234"
        val hash1 = PasswordHasher.hashPin(pin)
        val hash2 = PasswordHasher.hashPin(pin)

        assertNotEquals("Each hash must have a unique random salt", hash1, hash2)
        assertTrue("First hash should verify", PasswordHasher.verifyPin(pin, hash1))
        assertTrue("Second hash should verify", PasswordHasher.verifyPin(pin, hash2))
    }

    @Test
    fun `generateRecoveryCode matches expected format`() {
        val code = PasswordHasher.generateRecoveryCode()
        val regex = Regex("^KHARISMA-[A-Z0-9]{4}-[A-Z0-9]{4}$")
        assertTrue("Recovery code '$code' should match format KHARISMA-XXXX-XXXX", regex.matches(code))
    }

    @Test
    fun `verifyRecoveryCode is case-insensitive and trims whitespace`() {
        val code = "KHARISMA-ABCD-1234"
        val hash = PasswordHasher.hashRecoveryCode(code)

        assertTrue(PasswordHasher.verifyRecoveryCode("kharisma-abcd-1234", hash))
        assertTrue(PasswordHasher.verifyRecoveryCode("  KHARISMA-ABCD-1234  ", hash))
        assertFalse(PasswordHasher.verifyRecoveryCode("KHARISMA-WRONG-1234", hash))
    }
}
