package io.legado.app.utils

import app.cash.turbine.test
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for FlowExtensions — inline Flow operators for parallel/concurrent processing.
 *
 * Uses kotlinx-coroutines-test (runTest) and Turbine (test { awaitItem() }) for Flow assertions.
 * Skips Lifecycle-dependent operators (flowWithLifecycle*) which require AndroidX Lifecycle setup.
 */
class FlowExtensionsTest {

    // ═══════════════════════════════════════════════════
    // onEachIndexed
    // ═══════════════════════════════════════════════════

    @Test
    fun `onEachIndexed emits original values and tracks index`() = runTest {
        val indices = mutableListOf<Int>()
        val values = mutableListOf<Int>()
        val result = flowOf(10, 20, 30)
            .onEachIndexed { index, value ->
                indices.add(index)
                values.add(value)
            }
            .toList()
        assertEquals(listOf(0, 1, 2), indices)
        assertEquals(listOf(10, 20, 30), values)
        assertEquals(listOf(10, 20, 30), result)
    }

    @Test
    fun `onEachIndexed handles empty flow`() = runTest {
        val result = flowOf<Int>()
            .onEachIndexed { _, _ -> }
            .toList()
        assertTrue(result.isEmpty())
    }

    // ═══════════════════════════════════════════════════
    // mapIndexed
    // ═══════════════════════════════════════════════════

    @Test
    fun `mapIndexed transforms with index`() = runTest {
        val result = flowOf("a", "bb", "ccc")
            .mapIndexed { index, value -> "$index:${value.length}" }
            .toList()
        assertEquals(listOf("0:1", "1:2", "2:3"), result)
    }

    @Test
    fun `mapIndexed handles empty flow`() = runTest {
        val result = flowOf<Int>()
            .mapIndexed { index, value -> index + value }
            .toList()
        assertTrue(result.isEmpty())
    }

    // ═══════════════════════════════════════════════════
    // onEachParallel (flatMapMerge based)
    // ═══════════════════════════════════════════════════

    @Test
    fun `onEachParallel emits all values after action`() = runTest {
        val processed = mutableListOf<Int>()
        val result = flowOf(1, 2, 3)
            .onEachParallel(concurrency = 2) { processed.add(it) }
            .toList()
        assertEquals(listOf(1, 2, 3), result.sorted())
        assertTrue(processed.containsAll(listOf(1, 2, 3)))
    }

    @Test
    fun `onEachParallelSafe emits all values despite errors`() = runTest {
        val result = flowOf(1, 2, 3)
            .onEachParallelSafe(concurrency = 2) {
                if (it == 2) throw RuntimeException("simulated error")
            }
            .toList()
        assertEquals(listOf(1, 2, 3), result.sorted())
    }

    // ═══════════════════════════════════════════════════
    // onEachSemaphore
    // ═══════════════════════════════════════════════════

    @Test
    fun `onEachSemaphore emits all values`() = runTest {
        val result = flowOf(1, 2, 3)
            .onEachSemaphore(concurrency = 2) { /* no-op */ }
            .toList()
        assertEquals(listOf(1, 2, 3), result.sorted())
    }

    // ═══════════════════════════════════════════════════
    // mapParallel / mapParallelSafe
    // ═══════════════════════════════════════════════════

    @Test
    fun `mapParallel transforms all values`() = runTest {
        val result = flowOf(1, 2, 3)
            .mapParallel(concurrency = 2) { it * 2 }
            .toList()
        assertEquals(listOf(2, 4, 6), result.sorted())
    }

    @Test
    fun `mapParallelSafe transforms despite errors`() = runTest {
        val result = flowOf(1, 2, 3, 4, 5)
            .mapParallelSafe(concurrency = 3) {
                if (it % 2 == 0) throw RuntimeException("even error") else it * 10
            }
            .toList()
        // odd items succeed and emit, even items fail silently
        assertEquals(listOf(10, 30, 50), result.sorted())
    }

    // ═══════════════════════════════════════════════════
    // transformParallelSafe
    // ═══════════════════════════════════════════════════

    @Test
    fun `transformParallelSafe emits only when emit() called despite errors`() = runTest {
        // transform returns R (discarded), but may also emit via receiver.
        val result = flowOf(1, 2, 3)
            .transformParallelSafe(concurrency = 2) { value ->
                if (value == 2) throw RuntimeException("skip me")
                emit(value * 100)
                value * 100 // return value (discarded by implementation)
            }
            .toList()
        assertEquals(2, result.size)
        assertTrue(result.containsAll(listOf(100, 300)))
    }

    // ═══════════════════════════════════════════════════
    // mapNotNullParallel
    // ═══════════════════════════════════════════════════

    @Test
    fun `mapNotNullParallel filters nulls`() = runTest {
        val result = flowOf(1, 2, 3, 4, 5)
            .mapNotNullParallel(concurrency = 2) {
                if (it % 2 == 0) null else it
            }
            .toList()
        assertEquals(listOf(1, 3, 5), result.sorted())
    }

    // ═══════════════════════════════════════════════════
    // mapAsync (Semaphore-based)
    // ═══════════════════════════════════════════════════

    @Test
    fun `mapAsync with concurrency 1 processes sequentially`() = runTest {
        val result = flowOf(1, 2, 3)
            .mapAsync(concurrency = 1) { it * 2 }
            .toList()
        assertEquals(listOf(2, 4, 6), result)
    }

    @Test
    fun `mapAsync with concurrency 3 processes in parallel`() = runTest {
        val result = flowOf(10, 20, 30)
            .mapAsync(concurrency = 3) { it / 10 }
            .toList()
        assertEquals(listOf(1, 2, 3), result.sorted())
    }

    @Test
    fun `mapAsync emits items respecting semaphore`() = runTest {
        var concurrentCount = 0
        val maxConcurrent = mutableListOf<Int>()
        val result = flowOf(1, 2, 3, 4, 5)
            .mapAsync(concurrency = 2) {
                concurrentCount++
                maxConcurrent.add(concurrentCount)
                delay(10)
                concurrentCount--
                it
            }
            .toList()
        assertEquals(listOf(1, 2, 3, 4, 5), result.sorted())
        // max concurrency should be bounded by 2
        assertTrue(maxConcurrent.max() <= 2)
    }

    // ═══════════════════════════════════════════════════
    // mapAsyncIndexed
    // ═══════════════════════════════════════════════════

    @Test
    fun `mapAsyncIndexed preserves index`() = runTest {
        val result = flowOf("a", "b", "c")
            .mapAsyncIndexed(concurrency = 2) { index, value ->
                "$index=$value"
            }
            .toList()
        assertEquals(listOf("0=a", "1=b", "2=c"), result.sorted())
    }

    // ═══════════════════════════════════════════════════
    // onEachAsync
    // ═══════════════════════════════════════════════════

    @Test
    fun `onEachAsync emits original values after action`() = runTest {
        val sideEffects = mutableListOf<Int>()
        val result = flowOf(1, 2, 3)
            .onEachAsync(concurrency = 2) { sideEffects.add(it) }
            .toList()
        assertEquals(listOf(1, 2, 3), result.sorted())
        assertTrue(sideEffects.containsAll(listOf(1, 2, 3)))
    }

    // ═══════════════════════════════════════════════════
    // onEachAsyncIndexed
    // ═══════════════════════════════════════════════════

    @Test
    fun `onEachAsyncIndexed provides correct index`() = runTest {
        val indexedResults = mutableListOf<String>()
        val result = flowOf("x", "y", "z")
            .onEachAsyncIndexed(concurrency = 2) { index, value ->
                indexedResults.add("$index=$value")
            }
            .toList()
        assertEquals(listOf("x", "y", "z"), result.sorted())
        assertTrue(indexedResults.contains("0=x"))
        assertTrue(indexedResults.contains("1=y"))
        assertTrue(indexedResults.contains("2=z"))
    }

    // ═══════════════════════════════════════════════════
    // Verify all items emitted (order not guaranteed due to flatMapMerge)
    // ═══════════════════════════════════════════════════

    @Test
    fun `mapParallel emits all transformed values`() = runTest {
        val result = flowOf("a", "b", "c")
            .mapParallel(concurrency = 2) { it.uppercase() }
            .toList()
        assertEquals(3, result.size)
        assertTrue(result.containsAll(listOf("A", "B", "C")))
    }

    @Test
    fun `mapAsync emits all async transformed values`() = runTest {
        val result = flowOf(5, 10, 15)
            .mapAsync(concurrency = 2) { it * 2 }
            .toList()
        assertEquals(3, result.size)
        assertTrue(result.containsAll(listOf(10, 20, 30)))
    }
}
