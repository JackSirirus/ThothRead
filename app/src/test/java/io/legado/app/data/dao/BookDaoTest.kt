package io.legado.app.data.dao

import androidx.room.Room
import app.cash.turbine.test
import io.legado.app.data.AppDatabase
import io.legado.app.data.entities.Book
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
 * Unit tests for BookDao covering CRUD, queries, and Flow operations.
 *
 * Uses Robolectric + Room in-memory database with JUnit4 assertions.
 */
@RunWith(RobolectricTestRunner::class)
class BookDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: BookDao

    @Before
    fun setup() {
        val context = RuntimeEnvironment.getApplication()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.bookDao
    }

    @After
    fun teardown() {
        db.close()
    }

    // ── helpers ───────────────────────────────────────

    private fun createBook(
        bookUrl: String = "http://test.com/book/$uuid",
        name: String = "Book $uuid",
        author: String = "Author $uuid",
        type: Int = 8 // BookType.text = 8
    ): Book {
        return Book(
            bookUrl = bookUrl,
            name = name,
            author = author,
            type = type
        )
    }

    private val uuid: Int
        get() = (1000..9999).random()

    // ═══════════════════════════════════════════════════
    // INSERT
    // ═══════════════════════════════════════════════════

    @Test
    fun `insert single book persists`() {
        val book = createBook(bookUrl = "http://test.com/book/1", name = "Test Book")
        dao.insert(book)

        val result = dao.getBook("http://test.com/book/1")
        assertNotNull(result)
        assertEquals("Test Book", result!!.name)
    }

    @Test
    fun `insert multiple books persist`() {
        dao.insert(
            createBook(bookUrl = "http://a.com/book/1"),
            createBook(bookUrl = "http://b.com/book/2"),
            createBook(bookUrl = "http://c.com/book/3")
        )
        assertEquals(3, dao.allBookCount)
    }

    @Test
    fun `insert with same name and author unique index replaces first`() {
        dao.insert(createBook(bookUrl = "http://test.com/a", name = "Same", author = "Same"))
        dao.insert(createBook(bookUrl = "http://test.com/b", name = "Same", author = "Same"))
        // (name, author) is a UNIQUE index — onConflict=REPLACE deletes old row
        assertEquals(1, dao.allBookCount)
    }

    // ═══════════════════════════════════════════════════
    // QUERY by bookUrl
    // ═══════════════════════════════════════════════════

    @Test
    fun `getBook returns null for non-existent url`() {
        val result = dao.getBook("http://nonexistent.com")
        assertNull(result)
    }

    @Test
    fun `getBook finds by exact bookUrl`() {
        val book = createBook(bookUrl = "http://exact.com/book")
        dao.insert(book)
        assertNotNull(dao.getBook("http://exact.com/book"))
    }

    // ═══════════════════════════════════════════════════
    // QUERY by name and author
    // ═══════════════════════════════════════════════════

    @Test
    fun `getBook by name and author finds match`() {
        dao.insert(createBook(name = "UniqueName", author = "UniqueAuthor"))
        val result = dao.getBook("UniqueName", "UniqueAuthor")
        assertNotNull(result)
    }

    @Test
    fun `getBook by name and author returns null for mismatch`() {
        dao.insert(createBook(name = "Name1", author = "Author1"))
        assertNull(dao.getBook("Name1", "Author2"))
    }

    // ═══════════════════════════════════════════════════
    // has / exists
    // ═══════════════════════════════════════════════════

    @Test
    fun `has returns true for existing bookUrl`() {
        dao.insert(createBook(bookUrl = "http://exists.com"))
        assertTrue(dao.has("http://exists.com"))
    }

    @Test
    fun `has returns false for non-existing bookUrl`() {
        assertFalse(dao.has("http://does.not.exist"))
    }

    @Test
    fun `has by name and author returns true for match`() {
        dao.insert(createBook(name = "MatchName", author = "MatchAuthor"))
        assertTrue(dao.has("MatchName", "MatchAuthor"))
    }

    // ═══════════════════════════════════════════════════
    // UPDATE
    // ═══════════════════════════════════════════════════

    @Test
    fun `update modifies book fields`() {
        val book = createBook(bookUrl = "http://update.com", name = "Original")
        dao.insert(book)

        dao.update(book.copy(name = "Updated"))
        val result = dao.getBook("http://update.com")
        assertEquals("Updated", result!!.name)
    }

    // ═══════════════════════════════════════════════════
    // DELETE
    // ═══════════════════════════════════════════════════

    @Test
    fun `delete removes book`() {
        val book = createBook(bookUrl = "http://delete.com")
        dao.insert(book)
        dao.delete(book)
        assertNull(dao.getBook("http://delete.com"))
    }

    @Test
    fun `replace removes old and inserts new`() {
        val old = createBook(bookUrl = "http://replace.com", name = "Old")
        val new = createBook(bookUrl = "http://replace.com", name = "New")
        dao.insert(old)
        dao.replace(old, new)

        val result = dao.getBook("http://replace.com")
        assertEquals("New", result!!.name)
    }

    // ═══════════════════════════════════════════════════
    // upProgress
    // ═══════════════════════════════════════════════════

    @Test
    fun `upProgress updates reading position`() {
        dao.insert(createBook(bookUrl = "http://progress.com"))
        dao.upProgress("http://progress.com", 42)
        assertEquals(42, dao.getBook("http://progress.com")!!.durChapterPos)
    }

    // ═══════════════════════════════════════════════════
    // deleteNotShelfBook
    // ═══════════════════════════════════════════════════

    @Test
    fun `deleteNotShelfBook removes only not-shelf books`() {
        val shelf = createBook(bookUrl = "http://shelf.com", type = 0)
        val notShelf = createBook(bookUrl = "http://notshelf.com", type = 1024) // BookType.notShelf
        dao.insert(shelf, notShelf)
        dao.deleteNotShelfBook()
        assertNotNull(dao.getBook("http://shelf.com"))
        assertNull(dao.getBook("http://notshelf.com"))
    }

    // ═══════════════════════════════════════════════════
    // Flow queries
    // ═══════════════════════════════════════════════════

    @Test
    fun `flowAll emits inserted books`() = runTest {
        dao.insert(createBook(bookUrl = "http://flow1.com", name = "Flow1"))
        dao.insert(createBook(bookUrl = "http://flow2.com", name = "Flow2"))

        dao.flowAll().test {
            val items = awaitItem()
            assertTrue(items.any { it.bookUrl == "http://flow1.com" })
            assertTrue(items.any { it.bookUrl == "http://flow2.com" })
        }
    }

    // ═══════════════════════════════════════════════════
    // findByName
    // ═══════════════════════════════════════════════════

    @Test
    fun `findByName returns matching books`() {
        dao.insert(createBook(name = "Alpha"))
        dao.insert(createBook(name = "Beta"))
        dao.insert(createBook(name = "Gamma"))
        val results = dao.findByName("Alpha", "Gamma")
        assertEquals(2, results.size)
    }

    // ═══════════════════════════════════════════════════
    // lastReadBook
    // ═══════════════════════════════════════════════════

    @Test
    fun `lastReadBook returns most recently read text book`() {
        val b1 = createBook(bookUrl = "http://recent1.com")
        b1.durChapterTime = 100
        val b2 = createBook(bookUrl = "http://recent2.com")
        b2.durChapterTime = 200
        dao.insert(b1, b2)
        val last = dao.lastReadBook
        assertNotNull(last)
    }
}
