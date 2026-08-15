package com.stealthnotes.util

import java.security.MessageDigest

object CryptoUtils {
    fun hashPassword(input: String): String {
        val bytes = input.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return bytesToHex(digest)
    }

    fun verifyHash(input: String, hash: String): Boolean {
        return hashPassword(input) == hash
    }

    private fun bytesToHex(bytes: ByteArray): String {
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
