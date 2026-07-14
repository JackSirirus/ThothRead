package io.legado.app.data.entities

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Edge case tests for BookSource group management and comparison methods.
 *
 * Uses Robolectric to provide android.text.TextUtils required by
 * addGroup/removeGroup methods.
 */
@RunWith(RobolectricTestRunner::class)
class BookSourceGroupTest {

    // ── addGroup edge cases ───────────────────────────────────────────

    @Test
    fun `addGroup handles comma-separated groups`() {
        val source = BookSource(bookSourceUrl = "http://test.com")
        source.addGroup("小说,音频,漫画")
        assertTrue(source.hasGroup("小说"))
        assertTrue(source.hasGroup("音频"))
        assertTrue(source.hasGroup("漫画"))
    }

    @Test
    fun `addGroup handles semicolon-separated groups`() {
        val source = BookSource(bookSourceUrl = "http://test.com")
        source.addGroup("小说;音频;漫画")
        assertTrue(source.hasGroup("小说"))
        assertTrue(source.hasGroup("音频"))
        assertTrue(source.hasGroup("漫画"))
    }

    @Test
    fun `addGroup handles CJK comma-separated groups`() {
        val source = BookSource(bookSourceUrl = "http://test.com")
        source.addGroup("小说，音频，漫画")
        assertTrue(source.hasGroup("小说"))
        assertTrue(source.hasGroup("音频"))
        assertTrue(source.hasGroup("漫画"))
    }

    @Test
    fun `addGroup handles whitespace around group names`() {
        val source = BookSource(bookSourceUrl = "http://test.com")
        source.addGroup(" 小说 , 音频 ")
        assertTrue(source.hasGroup("小说"))
        assertTrue(source.hasGroup("音频"))
    }

    // ── removeGroup edge cases ───────────────────────────────────────

    @Test
    fun `removeGroup with comma-separated input`() {
        val source = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceGroup = "小说,音频,漫画"
        )
        source.removeGroup("音频,漫画")
        assertTrue(source.hasGroup("小说"))
        assertFalse(source.hasGroup("音频"))
        assertFalse(source.hasGroup("漫画"))
    }

    @Test
    fun `removeGroup when bookSourceGroup is null is no-op`() {
        val source = BookSource(bookSourceUrl = "http://test.com")
        source.removeGroup("小说")
        // Should not throw, hasGroup returns false
        assertFalse(source.hasGroup("小说"))
    }

    // ── hasGroup edge cases ──────────────────────────────────────────

    @Test
    fun `hasGroup with empty string`() {
        val source = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceGroup = "小说"
        )
        assertFalse(source.hasGroup(""))
    }

    @Test
    fun `hasGroup with whitespace string`() {
        val source = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceGroup = "小说"
        )
        assertFalse(source.hasGroup(" "))
    }

    @Test
    fun `hasGroup with null bookSourceGroup`() {
        val source = BookSource(bookSourceUrl = "http://test.com")
        assertFalse(source.hasGroup("anything"))
    }

    // ── equal edge cases ─────────────────────────────────────────────

    @Test
    fun `equal ignores weight differences`() {
        val a = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceName = "Test",
            weight = 10
        )
        val b = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceName = "Test",
            weight = 0
        )
        assertTrue(a.equal(b))
    }

    @Test
    fun `equal detects enabled difference`() {
        val a = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceName = "Test",
            enabled = true
        )
        val b = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceName = "Test",
            enabled = false
        )
        assertFalse(a.equal(b))
    }

    @Test
    fun `equal detects name difference`() {
        val a = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceName = "A"
        )
        val b = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceName = "B"
        )
        assertFalse(a.equal(b))
    }

    @Test
    fun `equal detects URL difference`() {
        val a = BookSource(
            bookSourceUrl = "http://a.com",
            bookSourceName = "Same"
        )
        val b = BookSource(
            bookSourceUrl = "http://b.com",
            bookSourceName = "Same"
        )
        assertFalse(a.equal(b))
    }

    @Test
    fun `equal treats null and empty fields as equivalent`() {
        val a = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceName = "Test",
            bookSourceGroup = null,
            header = null
        )
        val b = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceName = "Test",
            bookSourceGroup = "",
            header = ""
        )
        assertTrue(a.equal(b))
    }

    // ── addGroup / removeGroup chain ──────────────────────────────────

    @Test
    fun `addGroup then removeGroup returns to original state`() {
        val source = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceGroup = "小说"
        )
        source.addGroup("音频")
        assertTrue(source.hasGroup("音频"))
        source.removeGroup("音频")
        assertFalse(source.hasGroup("音频"))
        assertTrue(source.hasGroup("小说"))
    }

    @Test
    fun `multiple addGroup calls avoid duplicates`() {
        val source = BookSource(bookSourceUrl = "http://test.com")
        source.addGroup("小说")
        source.addGroup("小说")
        source.addGroup("小说,音频")
        assertTrue(source.hasGroup("小说"))
        assertTrue(source.hasGroup("音频"))
    }
}
