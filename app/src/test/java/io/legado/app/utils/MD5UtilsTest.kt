package io.legado.app.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream

/**
 * Unit tests for MD5Utils.
 *
 * Validates thread-local MessageDigest correctness, known-vector output,
 * InputStream hashing, and edge cases (null/empty inputs).
 *
 * All tests are pure JVM — no Android SDK needed.
 */
class MD5UtilsTest {

    // ═══════════════════════════════════════════════════
    // md5Encode(string)
    // ═══════════════════════════════════════════════════

    @Test
    fun `md5Encode produces known hex hash for empty string`() {
        val hash = MD5Utils.md5Encode("")
        // MD5("") = d41d8cd98f00b204e9800998ecf8427e
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", hash)
    }

    @Test
    fun `md5Encode produces known hash for simple string`() {
        val hash = MD5Utils.md5Encode("hello")
        assertEquals("5d41402abc4b2a76b9719d911017c592", hash)
    }

    @Test
    fun `md5Encode produces known hash for longer string`() {
        val hash = MD5Utils.md5Encode("The quick brown fox jumps over the lazy dog")
        assertEquals("9e107d9d372bb6826bd81d3542a419d6", hash)
    }

    @Test
    fun `md5Encode handles null as empty byte array`() {
        val hash = MD5Utils.md5Encode(null)
        // null → byteArrayOf() → same as empty string MD5
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", hash)
    }

    @Test
    fun `md5Encode is deterministic for same input`() {
        val input = "deterministic test input"
        val hash1 = MD5Utils.md5Encode(input)
        val hash2 = MD5Utils.md5Encode(input)
        assertEquals(hash1, hash2)
    }

    @Test
    fun `md5Encode produces different hashes for different inputs`() {
        val hash1 = MD5Utils.md5Encode("abc")
        val hash2 = MD5Utils.md5Encode("xyz")
        assertTrue(hash1 != hash2)
    }

    @Test
    fun `md5Encode output is lowercase hex`() {
        val hash = MD5Utils.md5Encode("MixedCase123!@#")
        // All hex characters should be lowercase
        assertTrue(hash.matches(Regex("^[0-9a-f]{32}$")))
    }

    // ═══════════════════════════════════════════════════
    // md5Encode16
    // ═══════════════════════════════════════════════════

    @Test
    fun `md5Encode16 returns middle 16 chars of full hash`() {
        // MD5("hello") = 5d41402abc4b2a76b9719d911017c592
        // chars 8..24 (0-indexed) = 2abc4b2a76b9719d
        val fullHash = MD5Utils.md5Encode("hello")
        val expected16 = fullHash.substring(8, 24)
        assertEquals(expected16, MD5Utils.md5Encode16("hello"))
    }

    @Test
    fun `md5Encode16 returns 16 character string`() {
        val hash = MD5Utils.md5Encode16("anything")
        assertEquals(16, hash.length)
    }

    @Test
    fun `md5Encode16 for empty string matches known vector`() {
        // full = d41d8cd98f00b204e9800998ecf8427e
        // 16   = 8f00b204e9800998
        assertEquals("8f00b204e9800998", MD5Utils.md5Encode16(""))
    }

    // ═══════════════════════════════════════════════════
    // md5Encode(inputStream)
    // ═══════════════════════════════════════════════════

    @Test
    fun `md5Encode InputStream produces same hash as string`() {
        val input = "stream content"
        val stringHash = MD5Utils.md5Encode(input)
        val streamHash = MD5Utils.md5Encode(ByteArrayInputStream(input.toByteArray()))
        assertEquals(stringHash, streamHash)
    }

    @Test
    fun `md5Encode empty InputStream matches empty string hash`() {
        val hash = MD5Utils.md5Encode(ByteArrayInputStream(ByteArray(0)))
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", hash)
    }

    @Test
    fun `md5Encode InputStream handles large content`() {
        val largeContent = "A".repeat(10000)
        val stringHash = MD5Utils.md5Encode(largeContent)
        val streamHash = MD5Utils.md5Encode(ByteArrayInputStream(largeContent.toByteArray()))
        assertEquals(stringHash, streamHash)
    }

    @Test
    fun `md5Encode InputStream is deterministic`() {
        val data = "repeatable".toByteArray()
        val hash1 = MD5Utils.md5Encode(ByteArrayInputStream(data))
        val hash2 = MD5Utils.md5Encode(ByteArrayInputStream(data.copyOf()))
        assertEquals(hash1, hash2)
    }

    // ═══════════════════════════════════════════════════
    // ThreadLocal consistency
    // ═══════════════════════════════════════════════════

    @Test
    fun `md5Encode thread local digest does not leak state between calls`() {
        // First call populates ThreadLocal, second call reuses but resets
        val hash1 = MD5Utils.md5Encode("first")
        val hash2 = MD5Utils.md5Encode("second")
        val hash3 = MD5Utils.md5Encode("first")
        assertEquals(hash1, hash3)
        assertTrue(hash1 != hash2)
    }
}
