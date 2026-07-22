package io.legado.app.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for TimeUtils — toTimeAgo and toDurationTime extensions.
 *
 * Pure JVM, no Android dependencies.
 */
class TimeUtilsTest {

    // ═══════════════════════════════════════════════════
    // toTimeAgo
    // ═══════════════════════════════════════════════════

    @Test
    fun `toTimeAgo returns 'N秒前' for recent time`() {
        val recent = System.currentTimeMillis() - 30_000L // 30 seconds ago
        val result = recent.toTimeAgo()
        assertEquals("30秒前", result)
    }

    @Test
    fun `toTimeAgo returns 'N分钟前' for minutes ago`() {
        val minutesAgo = System.currentTimeMillis() - 5 * 60_000L // 5 minutes ago
        val result = minutesAgo.toTimeAgo()
        assertEquals("5分钟前", result)
    }

    @Test
    fun `toTimeAgo returns 'N小时前' for hours ago`() {
        val hoursAgo = System.currentTimeMillis() - 3 * 3600_000L // 3 hours ago
        val result = hoursAgo.toTimeAgo()
        assertEquals("3小时前", result)
    }

    @Test
    fun `toTimeAgo returns 'N天前' for days ago`() {
        val daysAgo = System.currentTimeMillis() - 2 * 86400_000L // 2 days ago
        val result = daysAgo.toTimeAgo()
        assertEquals("2天前", result)
    }

    @Test
    fun `toTimeAgo returns 'N周前' for weeks ago`() {
        val weeksAgo = System.currentTimeMillis() - 3 * 604800_000L // 3 weeks ago
        val result = weeksAgo.toTimeAgo()
        assertEquals("3周前", result)
    }

    @Test
    fun `toTimeAgo returns 'N月前' for months ago`() {
        val monthsAgo = System.currentTimeMillis() - 2 * 2628000_000L // ~2 months ago
        val result = monthsAgo.toTimeAgo()
        assertEquals("2月前", result)
    }

    @Test
    fun `toTimeAgo returns 'N年前' for years ago`() {
        val yearsAgo = System.currentTimeMillis() - 2 * 31536000_000L // ~2 years ago
        val result = yearsAgo.toTimeAgo()
        assertEquals("2年前", result)
    }

    @Test
    fun `toTimeAgo returns 'N秒后' for future time`() {
        val future = System.currentTimeMillis() + 45_000L // 45 seconds from now
        val result = future.toTimeAgo()
        assertEquals("45秒后", result)
    }

    @Test
    fun `toTimeAgo returns 'N分钟后' for future minutes`() {
        val future = System.currentTimeMillis() + 10 * 60_000L // 10 minutes from now
        val result = future.toTimeAgo()
        assertEquals("10分钟后", result)
    }

    // ═══════════════════════════════════════════════════
    // toDurationTime
    // ═══════════════════════════════════════════════════

    @Test
    fun `toDurationTime formats seconds only`() {
        val result = 45_000.toDurationTime() // 45 seconds
        assertEquals("00:45", result)
    }

    @Test
    fun `toDurationTime formats minutes and seconds`() {
        val result = 125_000.toDurationTime() // 2 min 5 sec
        assertEquals("02:05", result)
    }

    @Test
    fun `toDurationTime formats hours`() {
        val result = 3661_000.toDurationTime() // 1 hr 1 min 1 sec
        assertEquals("1:01:01", result)
    }

    @Test
    fun `toDurationTime handles zero`() {
        val result = 0.toDurationTime()
        assertEquals("00:00", result)
    }

    @Test
    fun `toDurationTime handles large hours`() {
        val result = (10 * 3600_000).toDurationTime() // 10 hours
        assertEquals("10:00:00", result)
    }
}
