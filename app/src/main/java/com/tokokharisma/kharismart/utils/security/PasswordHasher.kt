package com.tokokharisma.kharismart.utils.security

import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.security.SecureRandom
import java.security.spec.InvalidKeySpecException
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Utility for hashing and verifying PINs and recovery codes using PBKDF2WithHmacSHA256.
 * Salt is 16 bytes generated via SecureRandom.
 * Iteration count is 10,000.
 * Output format: "saltHex:hashHex"
 */
object PasswordHasher {

    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 10_000
    private const val KEY_LENGTH = 256 // in bits
    private const val SALT_LENGTH = 16 // in bytes

    private val secureRandom = SecureRandom()

    fun hashPin(pin: String): String {
        val salt = ByteArray(SALT_LENGTH)
        secureRandom.nextBytes(salt)
        val hash = pbkdf2(pin.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        return "${bytesToHex(salt)}:${bytesToHex(hash)}"
    }

    fun verifyPin(pin: String, storedHash: String): Boolean {
        val parts = storedHash.split(":")
        if (parts.size != 2) return false
        val salt = hexToBytes(parts[0])
        val expectedHash = hexToBytes(parts[1])
        val calculatedHash = pbkdf2(pin.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        return MessageDigest.isEqual(calculatedHash, expectedHash)
    }

    /**
     * Generates a human-friendly recovery code in the format KHARISMA-XXXX-XXXX
     */
    fun generateRecoveryCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789" // avoid confusing characters (0/O, 1/I)
        val part1 = (1..4).map { chars[secureRandom.nextInt(chars.length)] }.joinToString("")
        val part2 = (1..4).map { chars[secureRandom.nextInt(chars.length)] }.joinToString("")
        return "KHARISMA-$part1-$part2"
    }

    /**
     * Hashes a recovery code normalized (trimmed and uppercase)
     */
    fun hashRecoveryCode(code: String): String {
        return hashPin(normalizeCode(code))
    }

    fun verifyRecoveryCode(code: String, storedHash: String): Boolean {
        return verifyPin(normalizeCode(code), storedHash)
    }

    private fun normalizeCode(code: String): String {
        return code.trim().uppercase().replace(" ", "")
    }

    private fun pbkdf2(chars: CharArray, salt: ByteArray, iterations: Int, keyLengthBits: Int): ByteArray {
        val spec = PBEKeySpec(chars, salt, iterations, keyLengthBits)
        val factory = SecretKeyFactory.getInstance(ALGORITHM)
        return factory.generateSecret(spec).encoded
    }

    private fun bytesToHex(bytes: ByteArray): String {
        val sb = StringBuilder(bytes.size * 2)
        for (b in bytes) {
            sb.append(String.format("%02x", b))
        }
        return sb.toString()
    }

    private fun hexToBytes(hex: String): ByteArray {
        val len = hex.length
        val data = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            data[i / 2] = ((Character.digit(hex[i], 16) shl 4) + Character.digit(hex[i + 1], 16)).toByte()
            i += 2
        }
        return data
    }
}
