package io.legado.app.data.entities

import io.legado.app.constant.BookType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Unit tests for Book entity — field defaults, computed properties, and utility methods.
 *
 * Book is a Room @Entity with @Parcelize, so Robolectric is needed for
 * Android SDK (Parcelable) support.
 */
@RunWith(RobolectricTestRunner::class)
class BookTest {

    // ═══════════════════════════════════════════════════
    // Default values
    // ═══════════════════════════════════════════════════

    @Test
    fun `default Book has empty bookUrl`() {
        val book = Book()
        assertEquals("", book.bookUrl)
    }

    @Test
    fun `default Book has local origin tag`() {
        val book = Book()
        assertEquals(BookType.localTag, book.origin)
    }

    @Test
    fun `default Book has text type`() {
        val book = Book()
        assertEquals(BookType.text, book.type)
    }

    @Test
    fun `default Book has canUpdate true`() {
        val book = Book()
        assertTrue(book.canUpdate)
    }

    @Test
    fun `default Book has zero group`() {
        val book = Book()
        assertEquals(0L, book.group)
    }

    // ═══════════════════════════════════════════════════
    // equals / hashCode
    // ═══════════════════════════════════════════════════

    @Test
    fun `equals is based on bookUrl`() {
        val a = Book(bookUrl = "http://test.com/book/1")
        val b = Book(bookUrl = "http://test.com/book/1")
        val c = Book(bookUrl = "http://test.com/book/2")
        assertEquals(a, b)
        assertFalse(a == c)
    }

    @Test
    fun `hashCode is based on bookUrl`() {
        val a = Book(bookUrl = "http://test.com/book/1")
        val b = Book(bookUrl = "http://test.com/book/1")
        assertEquals(a.hashCode(), b.hashCode())
    }

    // ═══════════════════════════════════════════════════
    // getRealAuthor
    // ═══════════════════════════════════════════════════

    @Test
    fun `getRealAuthor removes regex patterns from author`() {
        val book = Book(author = "测试 Author (www.example.com)")
        val result = book.getRealAuthor()
        assertFalse(result.contains("http"))
        assertTrue(result.contains("测试"))
    }

    @Test
    fun `getRealAuthor returns plain author unchanged`() {
        val book = Book(author = "鲁迅")
        assertEquals("鲁迅", book.getRealAuthor())
    }

    @Test
    fun `getRealAuthor handles empty author`() {
        val book = Book(author = "")
        assertEquals("", book.getRealAuthor())
    }

    // ═══════════════════════════════════════════════════
    // getUnreadChapterNum
    // ═══════════════════════════════════════════════════

    @Test
    fun `getUnreadChapterNum returns remaining chapters`() {
        val book = Book(totalChapterNum = 10, durChapterIndex = 3)
        assertEquals(6, book.getUnreadChapterNum())
    }

    @Test
    fun `getUnreadChapterNum returns zero at last chapter`() {
        val book = Book(totalChapterNum = 10, durChapterIndex = 9)
        assertEquals(0, book.getUnreadChapterNum())
    }

    @Test
    fun `getUnreadChapterNum never returns negative`() {
        val book = Book(totalChapterNum = 5, durChapterIndex = 10)
        assertTrue(book.getUnreadChapterNum() >= 0)
    }

    // ═══════════════════════════════════════════════════
    // getDisplayCover / getDisplayIntro
    // ═══════════════════════════════════════════════════

    @Test
    fun `getDisplayCover returns custom cover when set`() {
        val book = Book(coverUrl = "default.jpg", customCoverUrl = "custom.jpg")
        assertEquals("custom.jpg", book.getDisplayCover())
    }

    @Test
    fun `getDisplayCover falls back to default cover`() {
        val book = Book(coverUrl = "default.jpg")
        assertEquals("default.jpg", book.getDisplayCover())
    }

    @Test
    fun `getDisplayCover returns null when both are null`() {
        val book = Book()
        assertNull(book.getDisplayCover())
    }

    @Test
    fun `getDisplayIntro returns custom intro when set`() {
        val book = Book(intro = "default intro", customIntro = "custom intro")
        assertEquals("custom intro", book.getDisplayIntro())
    }

    @Test
    fun `getDisplayIntro falls back to default intro`() {
        val book = Book(intro = "default intro")
        assertEquals("default intro", book.getDisplayIntro())
    }

    // ═══════════════════════════════════════════════════
    // lastChapterIndex
    // ═══════════════════════════════════════════════════

    @Test
    fun `lastChapterIndex is total minus one`() {
        val book = Book(totalChapterNum = 20)
        assertEquals(19, book.lastChapterIndex)
    }

    @Test
    fun `lastChapterIndex handles empty chapter list`() {
        val book = Book(totalChapterNum = 0)
        assertEquals(-1, book.lastChapterIndex)
    }

    // ═══════════════════════════════════════════════════
    // config / readConfig
    // ═══════════════════════════════════════════════════

    @Test
    fun `config returns ReadConfig, creating if needed`() {
        val book = Book()
        assertNotNull(book.config)
        assertNotNull(book.readConfig)
    }

    @Test
    fun `setReverseToc stores value in config`() {
        val book = Book()
        book.setReverseToc(true)
        assertTrue(book.getReverseToc())
        book.setReverseToc(false)
        assertFalse(book.getReverseToc())
    }

    // ═══════════════════════════════════════════════════
    // variableMap
    // ═══════════════════════════════════════════════════

    @Test
    fun `variableMap returns empty map for null variable`() {
        val book = Book()
        assertTrue(book.variableMap.isEmpty())
    }

    @Test
    fun `variableMap parses JSON variable string`() {
        val book = Book(variable = """{"key":"value"}""")
        assertEquals("value", book.variableMap["key"])
    }

    @Test
    fun `variableMap returns empty map for malformed JSON`() {
        val book = Book(variable = "not-json")
        assertTrue(book.variableMap.isEmpty())
    }
}
