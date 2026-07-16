package io.legado.app.model

import android.app.Application
import android.content.Context
import android.content.Intent
import io.legado.app.constant.IntentAction
import io.legado.app.data.entities.BookSourcePart
import io.legado.app.help.CacheManager
import io.legado.app.service.CheckSourceService
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

/**
 * Unit tests for CheckSource config singleton.
 *
 * CheckSource is a Kotlin object providing read/write config fields,
 * lifecycle methods (start/stop/resume) that send intents to
 * CheckSourceService, and a human-readable summary string.
 *
 * Uses Robolectric to provide the Android context needed by:
 * - splitties.init.appCtx (for R.string access in summary)
 * - Context.startService() (for lifecycle intent tests)
 * - CacheManager (for putConfig persistence tests)
 */
@RunWith(RobolectricTestRunner::class)
class CheckSourceTest {

    private lateinit var context: Application

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        // Reset all config fields to known defaults before each test.
        // This avoids test pollution since CheckSource is a singleton.
        CheckSource.keyword = "我的"
        CheckSource.timeout = 180_000L
        CheckSource.wSourceComment = true
        CheckSource.checkDomain = false
        CheckSource.checkSearch = true
        CheckSource.checkDiscovery = true
        CheckSource.checkInfo = true
        CheckSource.checkCategory = true
        CheckSource.checkContent = true
    }

    @After
    fun tearDown() {
        // Restore defaults after each test to prevent state leakage.
        CheckSource.keyword = "我的"
        CheckSource.timeout = 180_000L
        CheckSource.wSourceComment = true
        CheckSource.checkDomain = false
        CheckSource.checkSearch = true
        CheckSource.checkDiscovery = true
        CheckSource.checkInfo = true
        CheckSource.checkCategory = true
        CheckSource.checkContent = true
    }

    // ── Default Values ──────────────────────────────────────────────────

    @Test
    fun `keyword default is 我的`() {
        // keyword is hardcoded in the object declaration, not loaded from CacheManager
        assertEquals("我的", CheckSource.keyword)
    }

    @Test
    fun `timeout default is 180000ms`() {
        // After @Before reset, timeout should be 180_000L
        assertEquals(180_000L, CheckSource.timeout)
    }

    @Test
    fun `all check toggles have correct defaults`() {
        // Verify the default state: probe everything except domain
        assertFalse("checkDomain default should be false", CheckSource.checkDomain)
        assertTrue("checkSearch default should be true", CheckSource.checkSearch)
        assertTrue("checkDiscovery default should be true", CheckSource.checkDiscovery)
        assertTrue("checkInfo default should be true", CheckSource.checkInfo)
        assertTrue("checkCategory default should be true", CheckSource.checkCategory)
        assertTrue("checkContent default should be true", CheckSource.checkContent)
        assertTrue("wSourceComment default should be true", CheckSource.wSourceComment)
    }

    // ── keyword ─────────────────────────────────────────────────────────

    @Test
    fun `keyword getter and setter work`() {
        CheckSource.keyword = "测试"
        assertEquals("测试", CheckSource.keyword)

        CheckSource.keyword = ""
        assertEquals("", CheckSource.keyword)

        CheckSource.keyword = "斗罗大陆"
        assertEquals("斗罗大陆", CheckSource.keyword)
    }

    // ── timeout ─────────────────────────────────────────────────────────

    @Test
    fun `timeout getter and setter work`() {
        CheckSource.timeout = 60_000L
        assertEquals(60_000L, CheckSource.timeout)

        CheckSource.timeout = 300_000L
        assertEquals(300_000L, CheckSource.timeout)

        CheckSource.timeout = 0L
        assertEquals(0L, CheckSource.timeout)
    }

    // ── checkDomain ─────────────────────────────────────────────────────

    @Test
    fun `checkDomain toggle works`() {
        assertFalse(CheckSource.checkDomain)
        CheckSource.checkDomain = true
        assertTrue(CheckSource.checkDomain)
        CheckSource.checkDomain = false
        assertFalse(CheckSource.checkDomain)
    }

    // ── checkSearch ─────────────────────────────────────────────────────

    @Test
    fun `checkSearch toggle works`() {
        assertTrue(CheckSource.checkSearch)
        CheckSource.checkSearch = false
        assertFalse(CheckSource.checkSearch)
        CheckSource.checkSearch = true
        assertTrue(CheckSource.checkSearch)
    }

    // ── checkDiscovery ──────────────────────────────────────────────────

    @Test
    fun `checkDiscovery toggle works`() {
        assertTrue(CheckSource.checkDiscovery)
        CheckSource.checkDiscovery = false
        assertFalse(CheckSource.checkDiscovery)
    }

    // ── checkInfo ───────────────────────────────────────────────────────

    @Test
    fun `checkInfo toggle works`() {
        assertTrue(CheckSource.checkInfo)
        CheckSource.checkInfo = false
        assertFalse(CheckSource.checkInfo)
    }

    // ── checkCategory ───────────────────────────────────────────────────

    @Test
    fun `checkCategory toggle works`() {
        assertTrue(CheckSource.checkCategory)
        CheckSource.checkCategory = false
        assertFalse(CheckSource.checkCategory)
    }

    // ── checkContent ────────────────────────────────────────────────────

    @Test
    fun `checkContent toggle works`() {
        assertTrue(CheckSource.checkContent)
        CheckSource.checkContent = false
        assertFalse(CheckSource.checkContent)
    }

    // ── wSourceComment ──────────────────────────────────────────────────

    @Test
    fun `wSourceComment toggle works`() {
        assertTrue(CheckSource.wSourceComment)
        CheckSource.wSourceComment = false
        assertFalse(CheckSource.wSourceComment)
        CheckSource.wSourceComment = true
        assertTrue(CheckSource.wSourceComment)
    }

    // ── summary ─────────────────────────────────────────────────────────

    @Test
    fun `summary is not empty after initialization`() {
        val summary = CheckSource.summary
        assertNotNull(summary)
        assertTrue("summary should not be blank", summary.isNotBlank())
    }

    @Test
    fun `summary contains timeout in seconds`() {
        CheckSource.timeout = 120_000L // 120 seconds
        val summary = CheckSource.summary
        assertTrue(
            "summary should contain '120' (the timeout in seconds)",
            summary.contains("120")
        )
    }

    @Test
    fun `summary changes when toggles change`() {
        // Capture summary with all toggles off
        CheckSource.checkSearch = false
        CheckSource.checkDiscovery = false
        CheckSource.checkInfo = false
        CheckSource.checkCategory = false
        CheckSource.checkContent = false
        val summaryAllOff = CheckSource.summary

        // Capture summary with domain and search on
        CheckSource.checkDomain = true
        CheckSource.checkSearch = true
        val summaryPartialOn = CheckSource.summary

        // The two summaries should differ because different items are enabled
        assertFalse(
            "summary should change when toggles change",
            summaryAllOff == summaryPartialOn
        )
    }

    @Test
    fun `summary with timeout 60sec includes 60`() {
        CheckSource.timeout = 60_000L
        CheckSource.checkSearch = true
        CheckSource.checkDiscovery = false
        CheckSource.checkInfo = false
        CheckSource.checkCategory = false
        CheckSource.checkContent = false
        CheckSource.checkDomain = false

        val summary = CheckSource.summary
        // Should contain "60" from timeout / 1000
        assertTrue(summary.contains("60"))
    }

    // ── putConfig ───────────────────────────────────────────────────────

    @Test
    fun `putConfig persists config values to CacheManager memory`() {
        // Set non-default values
        CheckSource.keyword = "玄幻"
        CheckSource.timeout = 90_000L
        CheckSource.wSourceComment = false
        CheckSource.checkDomain = true
        CheckSource.checkSearch = false
        CheckSource.checkDiscovery = false
        CheckSource.checkInfo = true
        CheckSource.checkCategory = true
        CheckSource.checkContent = false

        // Persist
        CheckSource.putConfig()

        // Verify that values stored in memory match what we set.
        // CacheManager.put() stores in memory LruCache before Room DB,
        // so getFromMemory() reflects the latest put.
        val memoryTimeout = CacheManager.getFromMemory("checkSourceTimeout")
        assertNotNull("timeout should be in memory cache", memoryTimeout)
        assertEquals("90000", memoryTimeout.toString())

        val memoryDomain = CacheManager.getFromMemory("checkDomain")
        assertNotNull("checkDomain should be in memory cache", memoryDomain)
        assertEquals("true", memoryDomain.toString())

        val memorySearch = CacheManager.getFromMemory("checkSearch")
        assertNotNull("checkSearch should be in memory cache", memorySearch)
        assertEquals("false", memorySearch.toString())

        val memoryComment = CacheManager.getFromMemory("wSourceComment")
        assertNotNull("wSourceComment should be in memory cache", memoryComment)
        assertEquals("false", memoryComment.toString())
    }

    @Test
    fun `putConfig with all toggles true stores correct booleans`() {
        CheckSource.checkDomain = true
        CheckSource.checkSearch = true
        CheckSource.checkDiscovery = true
        CheckSource.checkInfo = true
        CheckSource.checkCategory = true
        CheckSource.checkContent = true
        CheckSource.wSourceComment = true
        CheckSource.timeout = 180_000L

        CheckSource.putConfig()

        assertEquals("true", CacheManager.getFromMemory("checkDomain").toString())
        assertEquals("true", CacheManager.getFromMemory("checkSearch").toString())
        assertEquals("true", CacheManager.getFromMemory("checkContent").toString())
        assertEquals("180000", CacheManager.getFromMemory("checkSourceTimeout").toString())
    }

    // ── Lifecycle: start ────────────────────────────────────────────────

    @Test
    fun `start sends intent with start action`() {
        val sources = listOf(
            BookSourcePart(bookSourceUrl = "http://example.com/book1"),
            BookSourcePart(bookSourceUrl = "http://example.com/book2")
        )

        CheckSource.start(context, sources)

        val startedIntent: Intent? = shadowOf(context).nextStartedService
        assertNotNull("start() should send a service intent", startedIntent)
        assertEquals(
            IntentAction.start,
            startedIntent?.action
        )
        assertEquals(
            CheckSourceService::class.java.name,
            startedIntent?.component?.className
        )
    }

    @Test
    fun `start with empty sources does not crash`() {
        CheckSource.start(context, emptyList())

        val startedIntent: Intent? = shadowOf(context).nextStartedService
        assertNotNull("start() should send an intent even with empty sources", startedIntent)
        assertEquals(IntentAction.start, startedIntent?.action)
    }

    // ── Lifecycle: stop ─────────────────────────────────────────────────

    @Test
    fun `stop sends intent with stop action`() {
        CheckSource.stop(context)

        val startedIntent: Intent? = shadowOf(context).nextStartedService
        assertNotNull("stop() should send a service intent", startedIntent)
        assertEquals(IntentAction.stop, startedIntent?.action)
        assertEquals(
            CheckSourceService::class.java.name,
            startedIntent?.component?.className
        )
    }

    // ── Lifecycle: resume ───────────────────────────────────────────────

    @Test
    fun `resume sends intent with resume action`() {
        CheckSource.resume(context)

        val startedIntent: Intent? = shadowOf(context).nextStartedService
        assertNotNull("resume() should send a service intent", startedIntent)
        assertEquals(IntentAction.resume, startedIntent?.action)
        assertEquals(
            CheckSourceService::class.java.name,
            startedIntent?.component?.className
        )
    }

    // ── Lifecycle: all three intents are distinct ───────────────────────

    @Test
    fun `start stop and resume send distinct intents`() {
        val sources = listOf(BookSourcePart(bookSourceUrl = "http://test.com"))

        CheckSource.start(context, sources)
        val startIntent = shadowOf(context).nextStartedService

        CheckSource.stop(context)
        val stopIntent = shadowOf(context).nextStartedService

        CheckSource.resume(context)
        val resumeIntent = shadowOf(context).nextStartedService

        assertEquals(IntentAction.start, startIntent?.action)
        assertEquals(IntentAction.stop, stopIntent?.action)
        assertEquals(IntentAction.resume, resumeIntent?.action)
    }
}
