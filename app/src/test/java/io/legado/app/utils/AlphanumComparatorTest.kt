package io.legado.app.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for AlphanumComparator -- natural sort for mixed alpha-numeric strings.
 *
 * Pure JVM, no Android dependencies.
 */
class AlphanumComparatorTest {

    private val comparator = AlphanumComparator

    // ═══════════════════════════════════════════════════
    // Natural ordering: numbers sort numerically
    // ═══════════════════════════════════════════════════

    @Test
    fun `numeric chunk sorts by value not by character`() {
        val list = listOf("a10", "a2", "a1")
        val sorted = list.sortedWith(comparator)
        assertEquals(listOf("a1", "a2", "a10"), sorted)
    }

    @Test
    fun `purely numeric strings sort numerically`() {
        val list = listOf("100", "1", "20", "3")
        val sorted = list.sortedWith(comparator)
        assertEquals(listOf("1", "3", "20", "100"), sorted)
    }

    @Test
    fun `same length numbers preserve order`() {
        val list = listOf("05", "03", "01")
        val sorted = list.sortedWith(comparator)
        assertEquals(listOf("01", "03", "05"), sorted)
    }

    // ═══════════════════════════════════════════════════
    // Text ordering
    // ═══════════════════════════════════════════════════

    @Test
    fun `text chunks sort alphabetically`() {
        assertTrue(comparator.compare("apple", "banana") < 0)
    }

    @Test
    fun `equal strings return zero`() {
        assertEquals(0, comparator.compare("hello", "hello"))
    }

    @Test
    fun `same prefix with different text sorts by text`() {
        assertTrue(comparator.compare("ab", "ac") < 0)
    }

    // ═══════════════════════════════════════════════════
    // Mixed text and numbers
    // ═══════════════════════════════════════════════════

    @Test
    fun `version strings sort naturally`() {
        val list = listOf("v3.10", "v3.2", "v3.1", "v10.0")
        val sorted = list.sortedWith(comparator)
        assertEquals(listOf("v3.1", "v3.2", "v3.10", "v10.0"), sorted)
    }

    @Test
    fun `file names with numbers sort correctly`() {
        val list = listOf("file-9.txt", "file-10.txt", "file-1.txt")
        val sorted = list.sortedWith(comparator)
        assertEquals(listOf("file-1.txt", "file-9.txt", "file-10.txt"), sorted)
    }

    @Test
    fun `book chapter strings sort naturally`() {
        val list = listOf("chapter 10", "chapter 2", "chapter 1", "chapter 20")
        val sorted = list.sortedWith(comparator)
        assertEquals(listOf("chapter 1", "chapter 2", "chapter 10", "chapter 20"), sorted)
    }

    // ═══════════════════════════════════════════════════
    // Edge cases
    // ═══════════════════════════════════════════════════

    @Test
    fun `empty string sorts before non-empty`() {
        assertTrue(comparator.compare("", "a") < 0)
    }

    @Test
    fun `same strings produce consistent order`() {
        val list = listOf("abc", "abc", "abc")
        val sorted = list.sortedWith(comparator)
        assertEquals(listOf("abc", "abc", "abc"), sorted)
    }
}
