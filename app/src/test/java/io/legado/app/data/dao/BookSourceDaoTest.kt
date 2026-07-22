package io.legado.app.data.dao

import androidx.room.Room
import app.cash.turbine.test
import io.legado.app.data.AppDatabase
import io.legado.app.data.entities.BookSource
import io.legado.app.data.entities.BookSourcePart
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/**
 * Unit tests for BookSourceDao covering CRUD, query, update, and Flow operations.
 *
 * Uses Robolectric + Room in-memory database with JUnit4 assertions.
 */
@RunWith(RobolectricTestRunner::class)
class BookSourceDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: BookSourceDao

    @Before
    fun setup() {
        val context = RuntimeEnvironment.getApplication()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.bookSourceDao
    }

    @After
    fun teardown() {
        db.close()
    }

    // ── helpers ───────────────────────────────────────────────────────

    private fun createSource(
        url: String,
        name: String = "Source $url",
        group: String? = null,
        enabled: Boolean = true,
        enabledExplore: Boolean = true,
        customOrder: Int = 0
    ): BookSource {
        return BookSource(
            bookSourceUrl = url,
            bookSourceName = name,
            bookSourceGroup = group,
            enabled = enabled,
            enabledExplore = enabledExplore,
            customOrder = customOrder
        )
    }

    private fun insert(vararg sources: BookSource) {
        dao.insert(*sources)
    }

    // ════════════════════════════════════════════════════════════════════
    // INSERT
    // ════════════════════════════════════════════════════════════════════

    @Test
    fun `insert single source persists`() {
        val source = createSource(url = "http://test.com", name = "TestSource")
        dao.insert(source)

        val result = dao.getBookSource("http://test.com")
        assertNotNull(result)
        assertEquals("TestSource", result!!.bookSourceName)
    }

    @Test
    fun `insert multiple sources persist`() {
        val s1 = createSource(url = "http://a.com", name = "A")
        val s2 = createSource(url = "http://b.com", name = "B")
        val s3 = createSource(url = "http://c.com", name = "C")
        dao.insert(s1, s2, s3)

        assertEquals(3, dao.allCount())
    }

    @Test
    fun `insert with onConflict REPLACE overwrites same primary key`() {
        val first = createSource(url = "http://test.com", name = "Original")
        dao.insert(first)

        val replacement = createSource(
            url = "http://test.com",
            name = "Overwritten",
            group = "小说",
            enabled = false
        )
        dao.insert(replacement)

        val result = dao.getBookSource("http://test.com")
        assertNotNull(result)
        assertEquals("Overwritten", result!!.bookSourceName)
        assertEquals("小说", result.bookSourceGroup)
        assertFalse(result.enabled)
        assertEquals(1, dao.allCount())
    }

    @Test
    fun `insert preserves default field values`() {
        val source = BookSource(bookSourceUrl = "http://defaults.com")
        dao.insert(source)

        val result = dao.getBookSource("http://defaults.com")
        assertNotNull(result)
        assertTrue(result!!.enabled)           // default true
        assertTrue(result.enabledExplore)       // default true
        assertEquals(0, result.customOrder)     // default 0
        assertEquals(0, result.bookSourceType)  // default 0 (text)
        assertEquals("", result.bookSourceName) // default ""
    }

    @Test
    fun `insert source with custom values`() {
        val source = BookSource(
            bookSourceUrl = "http://custom.com",
            bookSourceName = "Custom",
            bookSourceGroup = "测试",
            customOrder = 42,
            enabled = false,
            enabledExplore = false,
            bookSourceType = 1
        )
        dao.insert(source)

        val result = dao.getBookSource("http://custom.com")
        assertNotNull(result)
        assertEquals("Custom", result!!.bookSourceName)
        assertEquals("测试", result.bookSourceGroup)
        assertEquals(42, result.customOrder)
        assertFalse(result.enabled)
        assertFalse(result.enabledExplore)
        assertEquals(1, result.bookSourceType)
    }

    // ════════════════════════════════════════════════════════════════════
    // QUERY — single
    // ════════════════════════════════════════════════════════════════════

    @Test
    fun `getBookSource returns source for existing key`() {
        insert(createSource(url = "http://found.com", name = "Found"))
        val result = dao.getBookSource("http://found.com")
        assertNotNull(result)
        assertEquals("Found", result!!.bookSourceName)
    }

    @Test
    fun `getBookSource returns null for missing key`() {
        insert(createSource(url = "http://exists.com"))
        val result = dao.getBookSource("http://missing.com")
        assertNull(result)
    }

    @Test
    fun `getBookSourcePart returns projection for existing key`() {
        insert(createSource(url = "http://part.com", name = "PartSource", group = "小说"))
        val result = dao.getBookSourcePart("http://part.com")
        assertNotNull(result)
        assertEquals("PartSource", result!!.bookSourceName)
        assertEquals("小说", result.bookSourceGroup)
        // BookSourcePart is read-only projection, so default calculated fields:
        assertFalse(result.hasLoginUrl)
        assertFalse(result.hasExploreUrl)
    }

    @Test
    fun `has returns true when source exists`() {
        insert(createSource(url = "http://has.com"))
        assertTrue(dao.has("http://has.com"))
    }

    @Test
    fun `has returns false when source does not exist`() {
        insert(createSource(url = "http://has.com"))
        assertFalse(dao.has("http://no-has.com"))
    }

    @Test
    fun `allCount returns correct count`() {
        assertEquals(0, dao.allCount())
        insert(
            createSource(url = "http://1.com"),
            createSource(url = "http://2.com"),
            createSource(url = "http://3.com")
        )
        assertEquals(3, dao.allCount())
    }

    // ════════════════════════════════════════════════════════════════════
    // QUERY — collection
    // ════════════════════════════════════════════════════════════════════

    @Test
    fun `all returns all sources`() {
        insert(
            createSource(url = "http://1.com"),
            createSource(url = "http://2.com", enabled = false)
        )
        val result = dao.all
        assertEquals(2, result.size)
    }

    @Test
    fun `allEnabled returns only enabled sources`() {
        insert(
            createSource(url = "http://en.com", enabled = true),
            createSource(url = "http://dis.com", enabled = false),
            createSource(url = "http://en2.com", enabled = true)
        )
        val result = dao.allEnabled
        assertEquals(2, result.size)
        result.forEach { assertTrue(it.enabled) }
    }

    @Test
    fun `search finds sources by name`() {
        insert(
            createSource(url = "http://x.com", name = "小说源"),
            createSource(url = "http://y.com", name = "漫画源"),
            createSource(url = "http://z.com", name = "音频源")
        )
        val result = dao.search("小说")
        assertEquals(1, result.size)
        assertEquals("小说源", result[0].bookSourceName)
    }

    @Test
    fun `search finds sources by group`() {
        insert(
            createSource(url = "http://a.com", name = "A", group = "精品"),
            createSource(url = "http://b.com", name = "B", group = "普通"),
            createSource(url = "http://c.com", name = "C", group = "精品,小说")
        )
        val result = dao.search("精品")
        assertEquals(2, result.size)
    }

    @Test
    fun `search finds sources by url substring`() {
        insert(
            createSource(url = "http://novel.com", name = "Novel"),
            createSource(url = "http://comic.com", name = "Comic")
        )
        val result = dao.search("novel")
        assertEquals(1, result.size)
        assertEquals("Novel", result[0].bookSourceName)
    }

    @Test
    fun `search returns empty list for no match`() {
        insert(
            createSource(url = "http://a.com", name = "Alpha"),
            createSource(url = "http://b.com", name = "Beta")
        )
        val result = dao.search("ZetaNotFound")
        assertTrue(result.isEmpty())
    }

    @Test
    fun `getByGroup filters by group name`() {
        insert(
            createSource(url = "http://1.com", name = "S1", group = "小说"),
            createSource(url = "http://2.com", name = "S2", group = "漫画"),
            createSource(url = "http://3.com", name = "S3", group = "小说,精品")
        )
        val result = dao.getByGroup("小说")
        assertEquals(2, result.size)
        result.forEach { assertTrue(it.bookSourceGroup!!.contains("小说")) }
    }

    @Test
    fun `getByGroup returns empty for non-matching group`() {
        insert(
            createSource(url = "http://1.com", group = "小说"),
            createSource(url = "http://2.com", group = "漫画")
        )
        val result = dao.getByGroup("音频")
        assertTrue(result.isEmpty())
    }

    @Test
    fun `allEnabledPart returns only enabled BookSourceParts`() {
        insert(
            createSource(url = "http://en.com", name = "Enabled", enabled = true),
            createSource(url = "http://dis.com", name = "Disabled", enabled = false)
        )
        val result = dao.allEnabledPart
        assertEquals(1, result.size)
        assertEquals("Enabled", result[0].bookSourceName)
    }

    // ════════════════════════════════════════════════════════════════════
    // UPDATE — toggle
    // ════════════════════════════════════════════════════════════════════

    @Test
    fun `enable toggles enabled flag to false`() {
        insert(createSource(url = "http://toggle.com", enabled = true))
        dao.enable("http://toggle.com", false)

        val result = dao.getBookSource("http://toggle.com")
        assertNotNull(result)
        assertFalse(result!!.enabled)
    }

    @Test
    fun `enable toggles enabled flag to true`() {
        insert(createSource(url = "http://toggle.com", enabled = false))
        dao.enable("http://toggle.com", true)

        val result = dao.getBookSource("http://toggle.com")
        assertNotNull(result)
        assertTrue(result!!.enabled)
    }

    @Test
    fun `enableExplore toggles explore flag`() {
        insert(createSource(url = "http://explore.com", enabledExplore = true))
        dao.enableExplore("http://explore.com", false)

        val result = dao.getBookSource("http://explore.com")
        assertNotNull(result)
        assertFalse(result!!.enabledExplore)
        assertTrue(result.enabled) // should not affect enabled
    }

    // ════════════════════════════════════════════════════════════════════
    // UPDATE — fields
    // ════════════════════════════════════════════════════════════════════

    @Test
    fun `upOrder changes customOrder`() {
        insert(createSource(url = "http://order.com", customOrder = 0))
        dao.upOrder("http://order.com", 99)

        val result = dao.getBookSource("http://order.com")
        assertNotNull(result)
        assertEquals(99, result!!.customOrder)
    }

    @Test
    fun `upGroup changes group string`() {
        insert(createSource(url = "http://group.com", group = "旧分组"))
        dao.upGroup("http://group.com", "新分组")

        val result = dao.getBookSource("http://group.com")
        assertNotNull(result)
        assertEquals("新分组", result!!.bookSourceGroup)
    }

    @Test
    fun `update entity modifies multiple fields`() {
        insert(createSource(url = "http://update.com", name = "Original", customOrder = 1))
        val updated = dao.getBookSource("http://update.com")!!.apply {
            bookSourceName = "Updated"
            bookSourceGroup = "新组"
            customOrder = 10
            enabled = false
        }
        dao.update(updated)

        val result = dao.getBookSource("http://update.com")
        assertNotNull(result)
        assertEquals("Updated", result!!.bookSourceName)
        assertEquals("新组", result.bookSourceGroup)
        assertEquals(10, result.customOrder)
        assertFalse(result.enabled)
    }

    // ════════════════════════════════════════════════════════════════════
    // GROUP MANAGEMENT
    // ════════════════════════════════════════════════════════════════════

    @Test
    fun `allGroups returns distinct processed groups`() {
        insert(
            createSource(url = "http://1.com", group = "小说"),
            createSource(url = "http://2.com", group = "小说"),       // duplicate
            createSource(url = "http://3.com", group = "漫画"),
            createSource(url = "http://4.com", group = null)          // null skip
        )
        val groups = dao.allGroups()
        assertTrue(groups.contains("小说"))
        assertTrue(groups.contains("漫画"))
        // null groups are excluded by dealGroups
        assertEquals(2, groups.size)
    }

    @Test
    fun `allEnabledGroups excludes disabled source groups`() {
        insert(
            createSource(url = "http://1.com", group = "小说", enabled = true),
            createSource(url = "http://2.com", group = "音频", enabled = false),
            createSource(url = "http://3.com", group = "漫画", enabled = true)
        )
        val groups = dao.allEnabledGroups()
        assertTrue(groups.contains("小说"))
        assertTrue(groups.contains("漫画"))
        assertFalse(groups.contains("音频"))
    }

    @Test
    fun `noGroup returns sources without group`() {
        insert(
            createSource(url = "http://1.com", group = "小说"),
            createSource(url = "http://2.com", group = null),
            createSource(url = "http://3.com", group = ""),
            createSource(url = "http://4.com", group = "未分组")       // "未分组" is a value, not null/empty
        )
        val result = dao.noGroup
        // Query filters bookSourceGroup IS NULL OR = '' — "未分组" has a value so excluded
        assertEquals(2, result.size)
    }

    // ════════════════════════════════════════════════════════════════════
    // DELETE
    // ════════════════════════════════════════════════════════════════════

    @Test
    fun `delete by entity removes source`() {
        val source = createSource(url = "http://del.com")
        insert(source)
        assertEquals(1, dao.allCount())

        dao.delete(source)
        assertEquals(0, dao.allCount())
        assertNull(dao.getBookSource("http://del.com"))
    }

    @Test
    fun `delete by key removes source`() {
        insert(createSource(url = "http://delkey.com"))
        assertEquals(1, dao.allCount())

        dao.delete("http://delkey.com")
        assertEquals(0, dao.allCount())
        assertFalse(dao.has("http://delkey.com"))
    }

    @Test
    fun `delete by key is no-op for non-existing key`() {
        insert(createSource(url = "http://keep.com"))
        dao.delete("http://nope.com")
        assertEquals(1, dao.allCount())
        assertTrue(dao.has("http://keep.com"))
    }

    @Test
    fun `delete by BookSourcePart list removes multiple sources`() {
        insert(
            createSource(url = "http://del1.com"),
            createSource(url = "http://del2.com"),
            createSource(url = "http://keep.com")
        )
        val parts = listOf(
            BookSourcePart(bookSourceUrl = "http://del1.com"),
            BookSourcePart(bookSourceUrl = "http://del2.com")
        )
        dao.delete(parts)

        assertEquals(1, dao.allCount())
        assertFalse(dao.has("http://del1.com"))
        assertFalse(dao.has("http://del2.com"))
        assertTrue(dao.has("http://keep.com"))
    }

    // ════════════════════════════════════════════════════════════════════
    // FLOW queries
    // ════════════════════════════════════════════════════════════════════

    @Test
    fun `flowAll emits all sources`() = runTest {
        insert(
            createSource(url = "http://f1.com", name = "F1"),
            createSource(url = "http://f2.com", name = "F2")
        )
        dao.flowAll().test {
            val items = awaitItem()
            assertEquals(2, items.size)
            assertEquals("F1", items[0].bookSourceName)
            assertEquals("F2", items[1].bookSourceName)
        }
    }

    @Test
    fun `flowAll emits empty when no data`() = runTest {
        dao.flowAll().test {
            val items = awaitItem()
            assertTrue(items.isEmpty())
        }
    }

    @Test
    fun `flowEnabled emits only enabled sources`() = runTest {
        insert(
            createSource(url = "http://en.com", name = "Enabled", enabled = true),
            createSource(url = "http://dis.com", name = "Disabled", enabled = false)
        )
        dao.flowEnabled().test {
            val items = awaitItem()
            assertEquals(1, items.size)
            assertEquals("Enabled", items[0].bookSourceName)
        }
    }

    @Test
    fun `flowDisabled emits only disabled sources`() = runTest {
        insert(
            createSource(url = "http://en.com", name = "Enabled", enabled = true),
            createSource(url = "http://dis.com", name = "Disabled", enabled = false)
        )
        dao.flowDisabled().test {
            val items = awaitItem()
            assertEquals(1, items.size)
            assertEquals("Disabled", items[0].bookSourceName)
        }
    }
}
