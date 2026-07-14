package io.legado.app.data.entities

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Unit tests for BookSource entity group management and comparison methods.
 *
 * Uses Robolectric to provide android.text.TextUtils which is required by
 * addGroup/removeGroup methods for joining group names.
 */
@RunWith(RobolectricTestRunner::class)
class BookSourceTest {

    // ── getDisPlayNameGroup ────────────────────────────────────────────

    @Test
    fun `getDisPlayNameGroup when group is null returns name only`() {
        val source = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceName = "TestSource"
        )
        assertEquals("TestSource", source.getDisPlayNameGroup())
    }

    @Test
    fun `getDisPlayNameGroup when group is set returns name with group`() {
        val source = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceName = "TestSource",
            bookSourceGroup = "小说"
        )
        assertEquals("TestSource (小说)", source.getDisPlayNameGroup())
    }

    @Test
    fun `getDisPlayNameGroup when group is blank returns name only`() {
        val source = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceName = "TestSource",
            bookSourceGroup = ""
        )
        assertEquals("TestSource", source.getDisPlayNameGroup())
    }

    // ── addGroup / removeGroup / hasGroup ──────────────────────────────

    @Test
    fun `addGroup adds to empty group`() {
        val source = BookSource(bookSourceUrl = "http://test.com")
        source.addGroup("小说")
        assertTrue(source.hasGroup("小说"))
    }

    @Test
    fun `addGroup appends to existing group`() {
        val source = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceGroup = "小说"
        )
        source.addGroup("音频")
        assertTrue(source.hasGroup("小说"))
        assertTrue(source.hasGroup("音频"))
    }

    @Test
    fun `removeGroup removes specific group`() {
        val source = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceGroup = "小说,音频"
        )
        source.removeGroup("音频")
        assertTrue(source.hasGroup("小说"))
        assertFalse(source.hasGroup("音频"))
    }

    @Test
    fun `hasGroup returns false when group is null`() {
        val source = BookSource(bookSourceUrl = "http://test2.com")
        assertFalse(source.hasGroup("小说"))
    }

    @Test
    fun `addGroup preserves existing groups and avoids duplicates`() {
        val source = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceGroup = "小说"
        )
        source.addGroup("小说")
        source.addGroup("音频")
        assertTrue(source.hasGroup("小说"))
        assertTrue(source.hasGroup("音频"))
    }

    @Test
    fun `removeGroup when group not present is no-op`() {
        val source = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceGroup = "小说"
        )
        source.removeGroup("音频")
        assertTrue(source.hasGroup("小说"))
    }

    // ── getInvalidGroupNames ──────────────────────────────────────────

    @Test
    fun `getInvalidGroupNames detects failure groups`() {
        val source = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceGroup = "小说,网站失效,音频"
        )
        assertEquals("网站失效", source.getInvalidGroupNames())
    }

    @Test
    fun `getInvalidGroupNames detects verification timeout`() {
        val source = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceGroup = "小说,校验超时"
        )
        assertEquals("校验超时", source.getInvalidGroupNames())
    }

    @Test
    fun `getInvalidGroupNames returns empty when no invalid groups`() {
        val source = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceGroup = "小说,音频"
        )
        assertEquals("", source.getInvalidGroupNames())
    }

    @Test
    fun `getInvalidGroupNames returns empty when group is null`() {
        val source = BookSource(bookSourceUrl = "http://test.com")
        assertEquals("", source.getInvalidGroupNames())
    }

    @Test
    fun `getInvalidGroupNames detects groups containing failure keyword`() {
        val source = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceGroup = "源失效"
        )
        assertEquals("源失效", source.getInvalidGroupNames())
    }

    // ── removeInvalidGroups ───────────────────────────────────────────

    @Test
    fun `removeInvalidGroups removes all invalid groups`() {
        val source = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceGroup = "小说,网站失效,音频"
        )
        source.removeInvalidGroups()
        assertTrue(source.hasGroup("小说"))
        assertTrue(source.hasGroup("音频"))
        assertFalse(source.hasGroup("网站失效"))
    }

    // ── equal ──────────────────────────────────────────────────────────

    @Test
    fun `equal returns true for identical sources`() {
        val a = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceName = "Test"
        )
        val b = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceName = "Test"
        )
        assertTrue(a.equal(b))
    }

    @Test
    fun `equal returns false for different names`() {
        val a = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceName = "Test"
        )
        val b = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceName = "Different"
        )
        assertFalse(a.equal(b))
    }

    @Test
    fun `equal returns false when enabled differs`() {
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
    fun `equal returns false for different URLs`() {
        val a = BookSource(
            bookSourceUrl = "http://test.com",
            bookSourceName = "Test"
        )
        val b = BookSource(
            bookSourceUrl = "http://other.com",
            bookSourceName = "Test"
        )
        assertFalse(a.equal(b))
    }
}
