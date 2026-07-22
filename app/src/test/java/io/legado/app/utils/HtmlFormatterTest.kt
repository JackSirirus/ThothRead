package io.legado.app.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for HtmlFormatter — HTML content cleaning and image preservation.
 *
 * Pure JVM (java.util.regex.Pattern only), no Android dependencies.
 */
class HtmlFormatterTest {

    // ═══════════════════════════════════════════════════
    // format — basic cleaning
    // ═══════════════════════════════════════════════════

    @Test
    fun `format returns empty string for null input`() {
        assertEquals("", HtmlFormatter.format(null))
    }

    @Test
    fun `format returns empty string for empty input`() {
        assertEquals("", HtmlFormatter.format(""))
    }

    @Test
    fun `format replaces nbsp with space`() {
        val result = HtmlFormatter.format("Hello&nbsp;World")
        assertEquals("Hello World", result)
    }

    @Test
    fun `format replaces consecutive nbsp with single space`() {
        val result = HtmlFormatter.format("A&nbsp;&nbsp;&nbsp;B")
        // (&nbsp;)+ → " " (single space)
        assertEquals("A B", result)
    }

    @Test
    fun `format removes HTML comments`() {
        val result = HtmlFormatter.format("text<!-- comment -->more")
        assertEquals("textmore", result)
    }

    @Test
    fun `format converts block tags to newline`() {
        val result = HtmlFormatter.format("before<p>inside</p>after")
        assertTrue(result.contains("\n"))
    }

    @Test
    fun `format strips inline HTML tags`() {
        val result = HtmlFormatter.format("<b>bold</b> and <i>italic</i>")
        assertEquals("bold and italic", result)
    }

    @Test
    fun `format handles plain text unchanged`() {
        val result = HtmlFormatter.format("Hello, this is plain text.")
        assertEquals("Hello, this is plain text.", result)
    }

    @Test
    fun `format removes thinsp and zwnj`() {
        val result = HtmlFormatter.format("A&thinsp;B&zwnj;C")
        assertEquals("ABC", result)
    }

    // ═══════════════════════════════════════════════════
    // format — indentation
    // ═══════════════════════════════════════════════════

    @Test
    fun `format adds indent after newline`() {
        val result = HtmlFormatter.format("<p>line1</p><p>line2</p>")
        assertTrue(result.contains("　　"))
    }

    @Test
    fun `format removes leading whitespace`() {
        val result = HtmlFormatter.format("   \n  content")
        assertFalse(result.startsWith(" "))
        assertFalse(result.startsWith("\n"))
    }

    @Test
    fun `format removes trailing whitespace`() {
        val result = HtmlFormatter.format("content\n  \n  ")
        assertFalse(result.endsWith(" "))
        assertFalse(result.endsWith("\n"))
    }

    // ═══════════════════════════════════════════════════
    // formatKeepImg
    // ═══════════════════════════════════════════════════

    @Test
    fun `formatKeepImg preserves img tags`() {
        val result = HtmlFormatter.formatKeepImg("text<img src='http://example.com/img.jpg'>more")
        assertTrue(result.contains("<img src="))
    }

    @Test
    fun `formatKeepImg removes non-img tags`() {
        val result = HtmlFormatter.formatKeepImg("<div>x</div>")
        assertFalse(result.contains("<div>"))
    }

    @Test
    fun `formatKeepImg returns empty for null input`() {
        assertEquals("", HtmlFormatter.formatKeepImg(null))
    }

    @Test
    fun `formatKeepImg handles text without HTML`() {
        val result = HtmlFormatter.formatKeepImg("plain text")
        assertEquals("plain text", result)
    }

    @Test
    fun `formatKeepImg extracts src from img tag`() {
        val html = """<div><img src="http://example.com/cover.jpg" alt="cover"/></div>"""
        val result = HtmlFormatter.formatKeepImg(html)
        assertTrue(result, result.contains("http://example.com/cover.jpg"))
    }
}
