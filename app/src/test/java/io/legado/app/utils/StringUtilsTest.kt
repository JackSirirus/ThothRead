package io.legado.app.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Unit tests for StringUtils singleton.
 *
 * Covers date formatting, character width conversion, Chinese numeral parsing,
 * string trimming, word count formatting, GZIP compression/decompression,
 * and various string utility methods.
 *
 * Uses Robolectric for android.text.TextUtils (trim) and android.util.Base64
 * (compress/unCompress) support.
 */
@RunWith(RobolectricTestRunner::class)
class StringUtilsTest {

    // ═══════════════════════════════════════════════════
    // dateConvert
    // ═══════════════════════════════════════════════════

    @Test
    fun `dateConvert returns empty string for parse failure`() {
        val result = StringUtils.dateConvert("not-a-date", "yyyy-MM-dd HH:mm")
        assertEquals("", result)
    }

    @Test
    fun `dateConvert returns empty string for empty input`() {
        val result = StringUtils.dateConvert("", "yyyy-MM-dd HH:mm")
        assertEquals("", result)
    }

    // ═══════════════════════════════════════════════════
    // toFirstCapital
    // ═══════════════════════════════════════════════════

    @Test
    fun `toFirstCapital uppercases first letter`() {
        assertEquals("Hello", StringUtils.toFirstCapital("hello"))
    }

    @Test
    fun `toFirstCapital preserves already capital`() {
        assertEquals("Hello", StringUtils.toFirstCapital("Hello"))
    }

    @Test
    fun `toFirstCapital handles single character`() {
        assertEquals("A", StringUtils.toFirstCapital("a"))
    }

    // ═══════════════════════════════════════════════════
    // halfToFull / fullToHalf
    // ═══════════════════════════════════════════════════

    @Test
    fun `halfToFull converts half-width chars INCLUDING spaces to full-width`() {
        // halfToFull converts ALL chars in 33..126 (including letters, digits, punctuation)
        // and space (32) to full-width equivalents.
        val result = StringUtils.halfToFull("a b")
        // full-width 'a' (FF41) + full-width space (3000) + full-width 'b' (FF42)
        assertEquals("\uFF41\u3000\uFF42", result)
    }

    @Test
    fun `halfToFull converts letters and digits to full-width`() {
        val result = StringUtils.halfToFull("ABCabc123")
        assertEquals("\uFF21\uFF22\uFF23\uFF41\uFF42\uFF43\uFF11\uFF12\uFF13", result)
    }

    @Test
    fun `fullToHalf converts full-width spaces to half-width`() {
        val result = StringUtils.fullToHalf("\uFF41\u3000\uFF42")
        assertEquals("a b", result)
    }

    @Test
    fun `fullToHalf converts full-width chars to half-width`() {
        val result = StringUtils.fullToHalf("\uFF21\uFF22\uFF23")
        assertEquals("ABC", result)
    }

    @Test
    fun `halfToFull and fullToHalf are inverses`() {
        val original = "Hello, 世界! 123"
        val full = StringUtils.halfToFull(original)
        val back = StringUtils.fullToHalf(full)
        assertEquals(original, back)
    }

    // ═══════════════════════════════════════════════════
    // chineseNumToInt
    // ═══════════════════════════════════════════════════

    @Test
    fun `chineseNumToInt parses simple digit form`() {
        assertEquals(1025, StringUtils.chineseNumToInt("一零二五"))
    }

    @Test
    fun `chineseNumToInt parses compound form`() {
        assertEquals(1025, StringUtils.chineseNumToInt("一千零二十五"))
    }

    @Test
    fun `chineseNumToInt parses shorthand form`() {
        assertEquals(1200, StringUtils.chineseNumToInt("一千二"))
    }

    @Test
    fun `chineseNumToInt parses tens`() {
        assertEquals(20, StringUtils.chineseNumToInt("二十"))
    }

    @Test
    fun `chineseNumToInt handles billions`() {
        assertEquals(100200000, StringUtils.chineseNumToInt("一亿零二十万"))
    }

    @Test
    fun `chineseNumToInt handles large compound number`() {
        assertEquals(123456789, StringUtils.chineseNumToInt("一亿二千三百四十五万六千七百八十九"))
    }

    @Test
    fun `chineseNumToInt returns -1 for invalid input`() {
        assertEquals(-1, StringUtils.chineseNumToInt("abc"))
    }

    @Test
    fun `chineseNumToInt handles '两' as 2`() {
        assertEquals(200, StringUtils.chineseNumToInt("两百"))
    }

    // ═══════════════════════════════════════════════════
    // stringToInt
    // ═══════════════════════════════════════════════════

    @Test
    fun `stringToInt parses plain number`() {
        assertEquals(42, StringUtils.stringToInt("42"))
    }

    @Test
    fun `stringToInt parses Chinese numeral`() {
        assertEquals(42, StringUtils.stringToInt("四十二"))
    }

    @Test
    fun `stringToInt returns -1 for null`() {
        assertEquals(-1, StringUtils.stringToInt(null))
    }

    @Test
    fun `stringToInt returns -1 for unparseable`() {
        assertEquals(-1, StringUtils.stringToInt("abc"))
    }

    // ═══════════════════════════════════════════════════
    // isContainNumber / isNumeric
    // ═══════════════════════════════════════════════════

    @Test
    fun `isContainNumber finds digits in string`() {
        assertTrue(StringUtils.isContainNumber("abc123"))
    }

    @Test
    fun `isContainNumber returns false for no digits`() {
        assertFalse(StringUtils.isContainNumber("abc"))
    }

    @Test
    fun `isNumeric matches integer`() {
        assertTrue(StringUtils.isNumeric("123"))
    }

    @Test
    fun `isNumeric matches negative integer`() {
        assertTrue(StringUtils.isNumeric("-123"))
    }

    @Test
    fun `isNumeric rejects decimal`() {
        assertFalse(StringUtils.isNumeric("12.3"))
    }

    @Test
    fun `isNumeric rejects non-numeric`() {
        assertFalse(StringUtils.isNumeric("abc"))
    }

    // ═══════════════════════════════════════════════════
    // wordCountFormat
    // ═══════════════════════════════════════════════════

    @Test
    fun `wordCountFormat formats under 10000`() {
        assertEquals("500字", StringUtils.wordCountFormat(500))
    }

    @Test
    fun `wordCountFormat formats over 10000`() {
        assertEquals("2万字", StringUtils.wordCountFormat(20000))
    }

    @Test
    fun `wordCountFormat formats zero`() {
        assertEquals("", StringUtils.wordCountFormat(0))
    }

    @Test
    fun `wordCountFormat string overload handles numeric`() {
        assertEquals("500字", StringUtils.wordCountFormat("500"))
    }

    @Test
    fun `wordCountFormat string overload passes through non-numeric`() {
        assertEquals("约500字", StringUtils.wordCountFormat("约500字"))
    }

    @Test
    fun `wordCountFormat string overload returns empty for null`() {
        assertEquals("", StringUtils.wordCountFormat(null))
    }

    // ═══════════════════════════════════════════════════
    // trim
    // ═══════════════════════════════════════════════════

    @Test
    fun `trim removes leading whitespace`() {
        assertEquals("hello", StringUtils.trim("  hello"))
    }

    @Test
    fun `trim removes trailing whitespace`() {
        assertEquals("hello", StringUtils.trim("hello  "))
    }

    @Test
    fun `trim removes both sides`() {
        assertEquals("hello", StringUtils.trim("  hello  "))
    }

    @Test
    fun `trim removes full-width spaces`() {
        assertEquals("hello", StringUtils.trim("\u3000hello\u3000"))
    }

    @Test
    fun `trim leaves one char for fully whitespace due to start_lt_end guard`() {
        // Implementation uses while(start < end) not while(start <= end),
        // so for odd-length all-space inputs one space remains.
        assertEquals(" ", StringUtils.trim("   "))
        assertEquals(" ", StringUtils.trim("  "))
    }

    @Test
    fun `trim returns empty for empty string`() {
        assertEquals("", StringUtils.trim(""))
    }

    @Test
    fun `trim preserves already clean string`() {
        assertEquals("hello", StringUtils.trim("hello"))
    }

    // ═══════════════════════════════════════════════════
    // repeat
    // ═══════════════════════════════════════════════════

    @Test
    fun `repeat concatenates string n times`() {
        assertEquals("abcabcabc", StringUtils.repeat("abc", 3))
    }

    @Test
    fun `repeat with 0 returns empty`() {
        assertEquals("", StringUtils.repeat("abc", 0))
    }

    @Test
    fun `repeat single character`() {
        assertEquals("****", StringUtils.repeat("*", 4))
    }

    // ═══════════════════════════════════════════════════
    // removeUTFCharacters
    // ═══════════════════════════════════════════════════

    @Test
    fun `removeUTFCharacters replaces unicode escapes`() {
        val result = StringUtils.removeUTFCharacters("\\u0048\\u0065\\u006C\\u006C\\u006F")
        assertEquals("Hello", result)
    }

    @Test
    fun `removeUTFCharacters returns null for null input`() {
        assertEquals(null, StringUtils.removeUTFCharacters(null))
    }

    @Test
    fun `removeUTFCharacters handles mixed content`() {
        val result = StringUtils.removeUTFCharacters("Hello \\u0057\\u006F\\u0072\\u006C\\u0064")
        assertEquals("Hello World", result)
    }

    @Test
    fun `removeUTFCharacters returns original if no escapes`() {
        assertEquals("Hello", StringUtils.removeUTFCharacters("Hello"))
    }

    // ═══════════════════════════════════════════════════
    // compress / unCompress (round-trip)
    // ═══════════════════════════════════════════════════

    @Test
    fun `compress and unCompress are inverses for short string`() {
        val original = "hello"
        val compressed = StringUtils.compress(original)
        assertTrue(compressed.isSuccess)
        val decompressed = StringUtils.unCompress(compressed.getOrThrow())
        assertTrue(decompressed.isSuccess)
        assertEquals(original, decompressed.getOrThrow())
    }

    @Test
    fun `compress and unCompress round-trip long string`() {
        val original = "The quick brown fox jumps over the lazy dog. ".repeat(10)
        val compressed = StringUtils.compress(original)
        assertTrue(compressed.isSuccess)
        val decompressed = StringUtils.unCompress(compressed.getOrThrow())
        assertTrue(decompressed.isSuccess)
        assertEquals(original, decompressed.getOrThrow())
    }

    @Test
    fun `compress produces shorter output for repetitive content`() {
        val repetitive = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
        val compressed = StringUtils.compress(repetitive)
        assertTrue(compressed.isSuccess)
        assertTrue(compressed.getOrThrow().length < repetitive.length)
    }

    @Test
    fun `compress returns empty for empty string`() {
        val result = StringUtils.compress("")
        assertTrue(result.isSuccess)
        assertEquals("", result.getOrThrow())
    }

    @Test
    fun `unCompress handles gzip compressed string`() {
        // Round-trip test with known content
        val original = "test data for decompression"
        val compressed = StringUtils.compress(original).getOrThrow()
        val decompressed = StringUtils.unCompress(compressed).getOrThrow()
        assertEquals(original, decompressed)
    }
}
