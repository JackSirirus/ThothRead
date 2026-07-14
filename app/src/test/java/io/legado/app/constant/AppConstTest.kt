package io.legado.app.constant

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for SHA-256 MessageDigest usage pattern in AppConst.
 *
 * These tests validate the correctness of the standard Java MessageDigest
 * approach used to replace hutool's DigestUtil, ensuring consistent hex
 * output and known-vector verification.
 */
class AppConstTest {

    // ── SHA-256 consistency ──────────────────────────────────────────

    @Test
    fun `sha256 returns consistent hex output`() {
        val input = "test input".toByteArray()
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(input)
        val hex = hash.joinToString("") { "%02X".format(it) }

        // SHA-256 always produces 32 bytes = 64 hex characters
        assertEquals(64, hex.length)

        // Same input should produce same output
        val digest2 = java.security.MessageDigest.getInstance("SHA-256")
        val hash2 = digest2.digest(input)
        val hex2 = hash2.joinToString("") { "%02X".format(it) }
        assertEquals(hex, hex2)
    }

    @Test
    fun `sha256 produces known correct hash for empty string`() {
        val input = "".toByteArray()
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(input)
        val hex = hash.joinToString("") { "%02X".format(it) }

        // SHA-256 of empty byte array is a well-known constant
        assertEquals(
            "E3B0C44298FC1C149AFBF4C8996FB92427AE41E4649B934CA495991B7852B855",
            hex
        )
    }

    @Test
    fun `sha256 produces lowercase hex with lowercase format`() {
        val input = "hello".toByteArray()
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(input)
        val hex = hash.joinToString("") { "%02x".format(it) }

        // All resulting hex characters should be lowercase
        assertTrue(hex.all { it !in 'A'..'F' })
        assertEquals(64, hex.length)
    }

    @Test
    fun `sha256 different inputs produce different hashes`() {
        val digest = java.security.MessageDigest.getInstance("SHA-256")

        val hex1 = digest.digest("apple".toByteArray())
            .joinToString("") { "%02X".format(it) }

        val hex2 = digest.digest("orange".toByteArray())
            .joinToString("") { "%02X".format(it) }

        // Different inputs must produce different hashes
        assertTrue(hex1 != hex2)
    }

    @Test
    fun `sha256 deterministic across digest instances`() {
        val input = "deterministic test".toByteArray()
        val hex1 = java.security.MessageDigest.getInstance("SHA-256")
            .digest(input)
            .joinToString("") { "%02X".format(it) }
        val hex2 = java.security.MessageDigest.getInstance("SHA-256")
            .digest(input)
            .joinToString("") { "%02X".format(it) }

        assertEquals(hex1, hex2)
    }
}
