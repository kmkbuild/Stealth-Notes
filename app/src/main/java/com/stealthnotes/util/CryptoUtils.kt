package com.stealthnotes.util

import java.security.MessageDigest
import java.security.SecureRandom

object CryptoUtils {

    private const val SALT_LENGTH = 16
    private const val DELIMITER = ":"

    /**
     * Hashes a password with a randomly generated salt.
     * Stored format: "hexSalt:hexHash"
     */
    fun hashPassword(input: String): String {
        val salt = generateSalt()
        val hash = hashWithSalt(input, salt)
        return "${bytesToHex(salt)}$DELIMITER$hash"
    }

    /**
     * Verifies input against a stored hash.
     * Supports both the new salted format ("salt:hash") and the legacy plain
     * SHA-256 format so existing stored PINs continue to work without
     * locking users out of their vault.
     */
    fun verifyHash(input: String, storedHash: String): Boolean {
        return if (storedHash.contains(DELIMITER)) {
            val parts = storedHash.split(DELIMITER, limit = 2)
            if (parts.size != 2) return false
            val salt = hexToBytes(parts[0])
            hashWithSalt(input, salt) == parts[1]
        } else {
            // Legacy path — plain SHA-256, no salt
            plainHash(input) == storedHash
        }
    }

    private fun generateSalt(): ByteArray {
        val bytes = ByteArray(SALT_LENGTH)
        SecureRandom().nextBytes(bytes)
        return bytes
    }

    private fun hashWithSalt(input: String, salt: ByteArray): String {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt)
        return bytesToHex(md.digest(input.toByteArray()))
    }

    private fun plainHash(input: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        return bytesToHex(md.digest(input.toByteArray()))
    }

    private fun bytesToHex(bytes: ByteArray): String {
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun hexToBytes(hex: String): ByteArray {
        return hex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    }
}
