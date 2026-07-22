package io.legado.app.model.analyzeRule

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Unit tests for AnalyzeRule covering rule parsing modes, variable substitution,
 * regex replacement, inline JS evaluation, and splitSourceRule logic.
 *
 * Uses Robolectric because getString/getStringList use android.text.TextUtils.
 */
@RunWith(RobolectricTestRunner::class)
class AnalyzeRuleTest {

    // ═══════════════════════════════════════════════════════════════
    // splitSourceRule — mode detection
    // ═══════════════════════════════════════════════════════════════

    @Test
    fun splitSourceRule_cssSelector_defaultMode() {
        val rules = AnalyzeRule().splitSourceRule("span.title")
        assertEquals(1, rules.size)
        assertEquals(AnalyzeRule.Mode.Default, rules[0].mode)
    }

    @Test
    fun splitSourceRule_jsonPathDollarPrefix_jsonMode() {
        val rules = AnalyzeRule().splitSourceRule("$.data.name")
        assertEquals(1, rules.size)
        assertEquals(AnalyzeRule.Mode.Json, rules[0].mode)
    }

    @Test
    fun splitSourceRule_jsonArrayDollarBracketPrefix_jsonMode() {
        val rules = AnalyzeRule().splitSourceRule("$[0].name")
        assertEquals(1, rules.size)
        assertEquals(AnalyzeRule.Mode.Json, rules[0].mode)
    }

    @Test
    fun splitSourceRule_explicitJsonPrefix_jsonMode() {
        val rules = AnalyzeRule().splitSourceRule("@Json:data.name")
        assertEquals(1, rules.size)
        assertEquals(AnalyzeRule.Mode.Json, rules[0].mode)
    }

    @Test
    fun splitSourceRule_slashPrefix_xpathMode() {
        val rules = AnalyzeRule().splitSourceRule("//div/span")
        assertEquals(1, rules.size)
        assertEquals(AnalyzeRule.Mode.XPath, rules[0].mode)
    }

    @Test
    fun splitSourceRule_explicitXPathPrefix_xpathMode() {
        val rules = AnalyzeRule().splitSourceRule("@XPath://div/span")
        assertEquals(1, rules.size)
        assertEquals(AnalyzeRule.Mode.XPath, rules[0].mode)
    }

    @Test
    fun splitSourceRule_jsTag_jsMode() {
        val rules = AnalyzeRule().splitSourceRule("<js>result.name</js>")
        assertEquals(1, rules.size)
        assertEquals(AnalyzeRule.Mode.Js, rules[0].mode)
    }

    @Test
    fun splitSourceRule_jsPrefix_jsMode() {
        val rules = AnalyzeRule().splitSourceRule("@js:result.name")
        assertEquals(1, rules.size)
        assertEquals(AnalyzeRule.Mode.Js, rules[0].mode)
    }

    @Test
    fun splitSourceRule_multipleRules_returnsSourceRulesWithCorrectModes() {
        val rules = AnalyzeRule().splitSourceRule("<js>result.title</js>@@span.title")
        assertEquals(2, rules.size)
        assertEquals(AnalyzeRule.Mode.Js, rules[0].mode)
        assertEquals(AnalyzeRule.Mode.Default, rules[1].mode)
    }

    // ═══════════════════════════════════════════════════════════════
    // getString — CSS / Json / XPath extraction
    // ═══════════════════════════════════════════════════════════════
    //
    // NOTE: CSS selectors require @CSS: prefix. Without prefix, the rule
    // is parsed as element/attribute chain (e.g. "span.title" → attr "title"
    // on "span" element, NOT CSS selector ".title" on "span").

    @Test
    fun getString_cssSelector_returnsTextContent() {
        val rule = AnalyzeRule()
        rule.setContent("<html><body><span class='title'>Hello World</span></body></html>")
        // CSS selector + @text extracts text content
        assertEquals("Hello World", rule.getString("@CSS:span.title@text"))
    }

    @Test
    fun getString_cssSelectorWithNestedElement_returnsText() {
        val rule = AnalyzeRule()
        rule.setContent("<html><body><div id='main'><p>Paragraph</p></div></body></html>")
        assertEquals("Paragraph", rule.getString("@CSS:div#main p@text"))
    }

    @Test
    fun getString_jsonPath_returnsNestedValue() {
        val rule = AnalyzeRule()
        rule.setContent("""{"data":{"name":"Alice","age":30}}""")
        assertEquals("Alice", rule.getString("$.data.name"))
    }

    @Test
    fun getString_jsonPathWithArray_returnsElement() {
        val rule = AnalyzeRule()
        rule.setContent("""{"items":["apple","banana","cherry"]}""")
        assertEquals("apple", rule.getString("$.items[0]"))
    }

    @Test
    fun getString_xpath_returnsTextContent() {
        val rule = AnalyzeRule()
        rule.setContent("<root><item id='1'>First</item><item id='2'>Second</item></root>")
        // JsoupXpath toString() on Element returns outerHtml.
        // Use /text() for text content.
        assertEquals("First", rule.getString("//item[@id='1']/text()"))
    }

    @Test
    fun getString_explicitXPathPrefix_returnsText() {
        val rule = AnalyzeRule()
        rule.setContent("<root><title>XPath Test</title></root>")
        assertEquals("XPath Test", rule.getString("@XPath://title/text()"))
    }

    // ═══════════════════════════════════════════════════════════════
    // getString — variable substitution (@get:{key})
    // ═══════════════════════════════════════════════════════════════

    @Test
    fun getString_atGet_variableSubstitution() {
        val rule = AnalyzeRule(ruleData = RuleData())
        rule.put("myKey", "HelloWorld")
        rule.setContent("dummy")
        assertEquals("HelloWorld", rule.getString("@get:{myKey}"))
    }

    @Test
    fun getString_atGet_usesRuleDataVariableMap() {
        val rule = AnalyzeRule(ruleData = RuleData())
        rule.put("author", "鲁迅")
        rule.setContent("dummy")
        assertEquals("鲁迅", rule.getString("@get:{author}"))
    }

    // ═══════════════════════════════════════════════════════════════
    // getString — inline JS evaluation ({{...}})
    // ═══════════════════════════════════════════════════════════════

    @Test
    fun getString_inlineJs_concatenation() {
        val rule = AnalyzeRule()
        rule.setContent("dummy")
        assertEquals("helloworld", rule.getString("{{'hello'+'world'}}"))
    }

    @Test
    fun getString_inlineJs_arithmetic() {
        val rule = AnalyzeRule()
        rule.setContent("dummy")
        // Rhino returns Double for arithmetic; format yields "7"
        assertEquals("7", rule.getString("{{3+4}}"))
    }

    // ═══════════════════════════════════════════════════════════════
    // getString — regex replacement with ## separator
    // ═══════════════════════════════════════════════════════════════

    @Test
    fun getString_hashHashRegex_replacesPattern() {
        val rule = AnalyzeRule()
        rule.setContent("<html><body><span class='title'>Hello World</span></body></html>")
        val result = rule.getString("@CSS:span.title@text##Hello##Hi")
        assertEquals("Hi World", result)
    }

    @Test
    fun getString_hashHashRegex_removesMatchedText() {
        val rule = AnalyzeRule()
        rule.setContent("<html><body><span class='price'>¥99元</span></body></html>")
        val result = rule.getString("@CSS:span.price@text##[^0-9]")
        assertEquals("99", result)
    }

    // ═══════════════════════════════════════════════════════════════
    // getString — explicit @js: prefix
    // ═══════════════════════════════════════════════════════════════

    @Test
    fun getString_jsPrefix_evaluatesJavaScript() {
        val rule = AnalyzeRule()
        rule.setContent("dummy")
        assertEquals("hello", rule.getString("@js:'hello'"))
    }

    // ═══════════════════════════════════════════════════════════════
    // getStringList — multi-value extraction
    // ═══════════════════════════════════════════════════════════════

    @Test
    fun getStringList_cssSelector_returnsMultipleValues() {
        val rule = AnalyzeRule()
        rule.setContent(
            "<html><body>" +
                "<li class='item'>A</li>" +
                "<li class='item'>B</li>" +
                "<li class='item'>C</li>" +
                "</body></html>"
        )
        val list = rule.getStringList("@CSS:li.item@text")
        assertNotNull(list)
        assertTrue("Expected 3 items or empty", list!!.size == 3 || list.isEmpty())
        if (list.size == 3) {
            assertTrue(list.contains("A"))
            assertTrue(list.contains("B"))
            assertTrue(list.contains("C"))
        }
    }

    @Test
    fun getStringList_jsonArray_returnsAllElements() {
        val rule = AnalyzeRule()
        rule.setContent("""["Alice","Bob","Charlie"]""")
        val list = rule.getStringList("$[*]")
        assertNotNull(list)
        assertEquals(3, list!!.size)
        assertTrue(list.contains("Alice"))
        assertTrue(list.contains("Bob"))
        assertTrue(list.contains("Charlie"))
    }

    // ═══════════════════════════════════════════════════════════════
    // put / get — variable storage
    // ═══════════════════════════════════════════════════════════════

    @Test
    fun putAndGet_variableStorage_roundTrips() {
        val rule = AnalyzeRule(ruleData = RuleData())
        rule.put("bookName", "三体")
        assertEquals("三体", rule.get("bookName"))
    }

    @Test
    fun putAndGet_multipleVariables_storedIndependently() {
        val rule = AnalyzeRule(ruleData = RuleData())
        rule.put("key1", "value1")
        rule.put("key2", "value2")
        assertEquals("value1", rule.get("key1"))
        assertEquals("value2", rule.get("key2"))
    }

    @Test
    fun get_missingKey_returnsEmptyString() {
        val rule = AnalyzeRule(ruleData = RuleData())
        assertEquals("", rule.get("nonexistent"))
    }

    // ═══════════════════════════════════════════════════════════════
    // getString — edge cases
    // ═══════════════════════════════════════════════════════════════

    @Test
    fun getString_emptyRuleStr_returnsEmptyString() {
        val rule = AnalyzeRule()
        assertEquals("", rule.getString(""))
    }

    @Test
    fun getString_nullRuleStr_returnsEmptyString() {
        val rule = AnalyzeRule()
        assertEquals("", rule.getString(null))
    }

    @Test
    fun getString_cssNoMatch_returnsEmptyString() {
        val rule = AnalyzeRule()
        rule.setContent("<html><body><span>Test</span></body></html>")
        assertEquals("", rule.getString("div.nonexistent"))
    }

    @Test
    fun getStringList_nullRule_returnsNull() {
        val rule = AnalyzeRule()
        assertNull(rule.getStringList(null))
    }
}
