package com.example.security

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class SaltedHash(
    val hashBase64: String,
    val saltBase64: String
)

/**
 * E88-style local credential cryptography using PBKDF2WithHmacSHA256,
 * per-credential 16-byte SecureRandom salt, and constant-time comparison.
 */
object SecurityCryptoHelper {

    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 65_536
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16
    private val secureRandom = SecureRandom()

    fun hashSecret(rawSecret: String): SaltedHash {
        val salt = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(salt)
        val digest = deriveKey(rawSecret.toCharArray(), salt)
        return SaltedHash(
            hashBase64 = Base64.encodeToString(digest, Base64.NO_WRAP),
            saltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        )
    }

    fun verifySecret(rawSecret: String, expectedHashBase64: String, saltBase64: String): Boolean {
        if (rawSecret.isEmpty() || expectedHashBase64.isEmpty() || saltBase64.isEmpty()) return false
        return runCatching {
            val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
            val expected = Base64.decode(expectedHashBase64, Base64.NO_WRAP)
            val actual = deriveKey(rawSecret.toCharArray(), salt)
            MessageDigest.isEqual(actual, expected)
        }.getOrDefault(false)
    }

    private fun deriveKey(chars: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(chars, salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance(ALGORITHM)
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    fun validateUsername(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.length < 4) return "Username minimal 4 karakter."
        if (trimmed.length > 20) return "Username maksimal 20 karakter."
        if (!trimmed.all { it.isLetterOrDigit() || it == '_' }) {
            return "Username hanya boleh huruf, angka, dan garis bawah (_)."
        }
        return null
    }

    fun validatePassword(raw: String): String? {
        if (raw.length < 6) return "Kata sandi minimal 6 karakter."
        return null
    }

    fun validatePin(raw: String): String? {
        if (raw.length != 6 || !raw.all { it.isDigit() }) {
            return "PIN transaksi wajib tepat 6 digit angka."
        }
        return null
    }

    fun validatePaymentAccount(number: String): String? {
        val digits = number.filter { it.isDigit() }
        if (digits.length < 8) return "Nomor rekening/e-wallet minimal 8 digit."
        return null
    }
}
