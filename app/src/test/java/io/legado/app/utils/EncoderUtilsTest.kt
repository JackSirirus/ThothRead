package io.legado.app.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Unit tests for EncoderUtils — escape, base64 encode/decode.
 *
 * Uses Robolectric for android.util.Base64 support.
 */
@RunWith(RobolectricTestRunner::class)
class EncoderUtilsTest {

    // ═══════════════════════════════════════════════════
    // escape
    // ═══════════════════════════════════════════════════

    @Test
    fun `escape leaves alphanumeric unchanged`() {
        assertEquals("abc123XYZ", EncoderUtils.escape("abc123XYZ"))
    }

    @Test
    fun `escape encodes special characters`() {
        val result = EncoderUtils.escape("hello world")
        assertEquals("hello%20world", result)
    }

    @Test
    fun `escape encodes unicode characters`() {
        val result = EncoderUtils.escape("你好")
        assertEquals("%u4f60%u597d", result)
    }

    @Test
    fun `escape encodes mixed content`() {
        val result = EncoderUtils.escape("a=b&c=d")
        assertEquals("a%3db%26c%3dd", result)
    }

    @Test
    fun `escape handles empty string`() {
        assertEquals("", EncoderUtils.escape(""))
    }

    // ═══════════════════════════════════════════════════
    // base64Encode / base64Decode round-trip
    // ═══════════════════════════════════════════════════

    @Test
    fun `base64 encode and decode round-trip string`() {
        val original = "Hello, 世界!"
        val encoded = EncoderUtils.base64Encode(original)
        assertTrue(encoded != null)
        val decoded = EncoderUtils.base64Decode(encoded!!)
        assertEquals(original, decoded)
    }

    @Test
    fun `base64 encode byte array returns string`() {
        val bytes = byteArrayOf(0x48, 0x65, 0x6C, 0x6C, 0x6F) // "Hello"
        val result = EncoderUtils.base64Encode(bytes)
        assertTrue(result.isNotEmpty())
    }

    @Test
    fun `base64 decode to byte array`() {
        val original = "Hello"
        val encoded = EncoderUtils.base64Encode(original)!!
        val bytes = EncoderUtils.base64DecodeToByteArray(encoded)
        assertTrue(bytes.isNotEmpty())
    }

    @Test
    fun `base64 encode and decode byte array round-trip`() {
        val original = "Test data with special chars: !@#$%^&*()"
        val encoded = EncoderUtils.base64Encode(original)
        val decoded = EncoderUtils.base64Decode(encoded!!)
        assertEquals(original, decoded)
    }
}
