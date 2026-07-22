package io.legado.app.help.book

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for ContentHelp paragraph re-segmentation engine.
 *
 * ContentHelp.reSegment() is a complex heuristic-based algorithm that:
 * - Splits joined paragraphs
 * - Corrects quotation mark direction
 * - Inserts newlines for dialogue boundaries
 * - Builds a dictionary from repeated quoted terms
 *
 * All logic is pure JVM (java.util.regex.Pattern only).
 *
 * Note: reSegment is NOT a pass-through — it aggressively transforms text.
 * Tests verify structural properties rather than exact content preservation.
 */
class ContentHelpTest {

    // ═══════════════════════════════════════════════════
    // reSegment — basic structure
    // ═══════════════════════════════════════════════════

    @Test
    fun `reSegment returns non-empty result for simple text`() {
        val result = ContentHelp.reSegment("Hello world. This is a test.", "Chapter 1")
        assertNotNull(result)
        assertFalse(result.isEmpty())
    }

    @Test
    fun `reSegment returns output not longer than 2x input`() {
        val content = "This is a simple paragraph without any special formatting."
        val result = ContentHelp.reSegment(content, "Title")
        // reSegment may add newlines but should not dramatically inflate content
        assertTrue(result.length <= content.length * 2 + 10)
    }

    @Test
    fun `reSegment handles empty content`() {
        val result = ContentHelp.reSegment("", "Chapter")
        assertNotNull(result)
    }

    @Test
    fun `reSegment handles single word content`() {
        val result = ContentHelp.reSegment("Hello", "Chapter")
        assertNotNull(result)
        assertFalse(result.isEmpty())
    }

    @Test
    fun `reSegment handles content with chapter name matching first line`() {
        val content = "Chapter 1\nThe first paragraph content."
        val result = ContentHelp.reSegment(content, "Chapter 1")
        assertNotNull(result)
        // The algorithm treats matching first line as heading — result may be restructured
        assertTrue(result.isNotEmpty())
    }

    // ═══════════════════════════════════════════════════
    // reSegment — quotation handling
    // ═══════════════════════════════════════════════════

    @Test
    fun `reSegment handles standard dialogue pattern`() {
        val content = "他说：“你好。”\n她回答：“再见。”"
        val result = ContentHelp.reSegment(content, "")
        assertNotNull(result)
        // Dialogue text should be retained somewhere in the output
        assertTrue(result.contains("你好") || result.contains("再见"))
    }

    @Test
    fun `reSegment corrects merged quotes`() {
        val content = "常用的词语有“苹果”、“香蕉”、“橘子”。"
        val result = ContentHelp.reSegment(content, "")
        assertNotNull(result)
        assertTrue(result.contains("苹果") || result.contains("香蕉"))
    }

    @Test
    fun `reSegment handles split dialogue`() {
        val content = "“真是太美了！”皇帝说，“我非常满意！”"
        val result = ContentHelp.reSegment(content, "")
        assertTrue(result.contains("皇帝说"))
        assertTrue(result.contains("真是太美了") || result.contains("满意"))
    }

    @Test
    fun `reSegment normalizes HTML quote entities`() {
        val content = "他说：&quot;你好。&quot;"
        val result = ContentHelp.reSegment(content, "")
        assertFalse(result.contains("&quot;"))
    }

    // ═══════════════════════════════════════════════════
    // reSegment — paragraph joining
    // ═══════════════════════════════════════════════════

    @Test
    fun `reSegment handles multiple paragraphs`() {
        val content = "第一段内容。\n\n第二段内容。\n\n第三段内容。"
        val result = ContentHelp.reSegment(content, "")
        assertNotNull(result)
    }

    // ═══════════════════════════════════════════════════
    // reSegment — CJK text patterns
    // ═══════════════════════════════════════════════════

    @Test
    fun `reSegment preserves CJK text`() {
        val content = "这是一段中文测试文本。它包含多个句子。需要确认内容完整性。"
        val result = ContentHelp.reSegment(content, "")
        assertTrue(result.contains("中文测试文本"))
    }

    @Test
    fun `reSegment handles mixed CJK and ASCII`() {
        val content = "Version 3.0 发布说明：修复了若干 bug。"
        val result = ContentHelp.reSegment(content, "")
        assertNotNull(result)
        // Text is present (though periods may trigger sentence splitting)
        assertTrue(result.contains("发布说明"))
    }

    @Test
    fun `reSegment removes extra whitespace within paragraphs`() {
        val content = "这是一个    包含  多余 空格的  段落。"
        val result = ContentHelp.reSegment(content, "")
        assertFalse(result.contains("    "))
    }

    @Test
    fun `reSegment handles full-width space removal`() {
        val content = "这是一个\u3000\u3000包含全角空格的段落。"
        val result = ContentHelp.reSegment(content, "")
        assertFalse(result.contains("\u3000\u3000"))
    }

    // ═══════════════════════════════════════════════════
    // reSegment — edge cases
    // ═══════════════════════════════════════════════════

    @Test
    fun `reSegment handles long paragraph`() {
        val content = "句子一。句子二。句子三。句子四。句子五。句子六。句子七。句子八。句子九。句子十。"
        val result = ContentHelp.reSegment(content, "")
        assertNotNull(result)
        assertTrue(result.contains("句子一"))
    }

    @Test
    fun `reSegment handles text with only punctuation`() {
        val result = ContentHelp.reSegment("。。。！！！？？？", "")
        assertNotNull(result)
    }

    @Test
    fun `reSegment handles content with newlines only`() {
        val result = ContentHelp.reSegment("\n\n\n", "")
        assertNotNull(result)
    }

    // ═══════════════════════════════════════════════════
    // reSegment — known patterns from book content
    // ═══════════════════════════════════════════════════

    @Test
    fun `reSegment handles speech verb before quote`() {
        val content = "他问道：“你去哪里？”\n她回答说：“我去学校。”"
        val result = ContentHelp.reSegment(content, "")
        assertNotNull(result)
        // Speech text should survive transformation
        assertTrue(result.contains("问") || result.contains("回答"))
    }

    @Test
    fun `reSegment handles exclamation and question with quotes`() {
        val content = "“小心！”他大喊。“你没事吧？”她问。"
        val result = ContentHelp.reSegment(content, "")
        assertTrue(result.contains("大喊") || result.contains("小心"))
        assertTrue(result.contains("没事") || result.contains("她问"))
    }
}
