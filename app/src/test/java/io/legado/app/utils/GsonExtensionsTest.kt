package io.legado.app.utils

import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.lang.reflect.Type

/**
 * Unit tests for GsonExtensions — GSON instances, fromJsonObject/fromJsonArray,
 * writeToOutputStream, and custom deserializers.
 *
 * Uses Robolectric to support @Parcelize entity classes used by GSON's
 * rule-specific type adapter registrations.
 */
@RunWith(RobolectricTestRunner::class)
class GsonExtensionsTest {

    /** Mock deserialization context for testing custom deserializers in isolation. */
    private val mockContext = object : JsonDeserializationContext {
        override fun <T : Any?> deserialize(json: JsonElement?, typeOfT: Type?): T? = null
    }

    // ═══════════════════════════════════════════════════
    // GSON instances
    // ═══════════════════════════════════════════════════

    @Test
    fun `INITIAL_GSON is properly constructed`() {
        assertNotNull(INITIAL_GSON)
    }

    @Test
    fun `GSON is properly constructed`() {
        assertNotNull(GSON)
    }

    @Test
    fun `GSONStrict is properly constructed`() {
        assertNotNull(GSONStrict)
    }

    // ═══════════════════════════════════════════════════
    // fromJsonObject (String)
    // ═══════════════════════════════════════════════════

    @Test
    fun `fromJsonObject parses simple map`() {
        val json = """{"name":"test","value":42}"""
        val result = GSON.fromJsonObject<Map<String, Any?>>(json)
        assertTrue(result.isSuccess)
        val map = result.getOrThrow()
        assertEquals("test", map["name"])
    }

    @Test
    fun `fromJsonObject parses nested object`() {
        val json = """{"user":{"name":"Alice","age":30}}"""
        val result = GSON.fromJsonObject<Map<String, Any?>>(json)
        assertTrue(result.isSuccess)
        val map = result.getOrThrow()["user"] as Map<*, *>
        assertEquals("Alice", map["name"])
    }

    @Test
    fun `fromJsonObject returns failure for null input`() {
        val json: String? = null
        val result = GSON.fromJsonObject<Map<String, Any?>>(json)
        assertTrue(result.isFailure)
    }

    @Test
    fun `fromJsonObject returns failure for malformed json`() {
        val result = GSON.fromJsonObject<Map<String, Any?>>("{invalid}")
        assertTrue(result.isFailure)
    }

    @Test
    fun `fromJsonObject parses empty object`() {
        val result = GSON.fromJsonObject<Map<String, Any?>>("{}")
        assertTrue(result.isSuccess)
        assertTrue(result.getOrThrow().isEmpty())
    }

    // ═══════════════════════════════════════════════════
    // fromJsonArray (String)
    // ═══════════════════════════════════════════════════

    @Test
    fun `fromJsonArray parses string list`() {
        val json = """["a","b","c"]"""
        val result = GSON.fromJsonArray<String>(json)
        assertTrue(result.isSuccess)
        assertEquals(listOf("a", "b", "c"), result.getOrThrow())
    }

    @Test
    fun `fromJsonArray parses object list`() {
        val json = """[{"id":1},{"id":2}]"""
        val result = GSON.fromJsonArray<Map<String, Any?>>(json)
        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrThrow().size)
    }

    @Test
    fun `fromJsonArray returns failure for null input`() {
        val json: String? = null
        val result = GSON.fromJsonArray<String>(json)
        assertTrue(result.isFailure)
    }

    @Test
    fun `fromJsonArray returns failure for malformed json`() {
        val result = GSON.fromJsonArray<String>("[,")
        assertTrue(result.isFailure)
    }

    @Test
    fun `fromJsonArray returns failure for object not array`() {
        val result = GSON.fromJsonArray<String>("""{"a":1}""")
        assertTrue(result.isFailure)
    }

    @Test
    fun `fromJsonArray returns empty list for empty array`() {
        val result = GSON.fromJsonArray<String>("[]")
        assertTrue(result.isSuccess)
        assertTrue(result.getOrThrow().isEmpty())
    }

    // ═══════════════════════════════════════════════════
    // fromJsonObject / fromJsonArray (InputStream)
    // ═══════════════════════════════════════════════════

    @Test
    fun `fromJsonObject InputStream parses correctly`() {
        val json = """{"key":"value"}"""
        val stream = ByteArrayInputStream(json.toByteArray())
        val result = GSON.fromJsonObject<Map<String, Any?>>(stream)
        assertTrue(result.isSuccess)
        assertEquals("value", result.getOrThrow()["key"])
    }

    @Test
    fun `fromJsonObject InputStream returns failure for null`() {
        val result = GSON.fromJsonObject<Map<String, Any?>>(null as ByteArrayInputStream?)
        assertTrue(result.isFailure)
    }

    @Test
    fun `fromJsonArray InputStream parses correctly`() {
        val json = """[1,2,3]"""
        val stream = ByteArrayInputStream(json.toByteArray())
        val result = GSON.fromJsonArray<Number>(stream)
        assertTrue(result.isSuccess)
        assertEquals(3, result.getOrThrow().size)
    }

    @Test
    fun `fromJsonArray InputStream returns failure for null`() {
        val result = GSON.fromJsonArray<String>(null as ByteArrayInputStream?)
        assertTrue(result.isFailure)
    }

    // ═══════════════════════════════════════════════════
    // writeToOutputStream
    // ═══════════════════════════════════════════════════

    @Test
    fun `writeToOutputStream writes single object`() {
        val output = ByteArrayOutputStream()
        val data = mapOf("a" to 1, "b" to "two")
        GSON.writeToOutputStream(output, data)
        val json = output.toString("UTF-8")
        assertTrue(json.contains("\"a\""))
        assertTrue(json.contains("\"b\""))
    }

    @Test
    fun `writeToOutputStream writes list of objects`() {
        val output = ByteArrayOutputStream()
        val data = listOf(mapOf("x" to 1), mapOf("x" to 2))
        GSON.writeToOutputStream(output, data)
        val json = output.toString("UTF-8")
        // Should be a JSON array with 2 elements
        assertTrue(json.startsWith("["))
        assertTrue(json.endsWith("]"))
        assertTrue(json.contains("\"x\""))
    }

    // ═══════════════════════════════════════════════════
    // genericType
    // ═══════════════════════════════════════════════════

    @Test
    fun `genericType produces valid TypeToken`() {
        val type = genericType<Map<String, Any?>>()
        assertNotNull(type)
    }

    // ═══════════════════════════════════════════════════
    // custom deserializers
    // ═══════════════════════════════════════════════════

    @Test
    fun `StringJsonDeserializer extracts string from primitive`() {
        val deserializer = StringJsonDeserializer()
        val json = GSON.toJsonTree("hello")
        val result = deserializer.deserialize(json, String::class.java, mockContext)
        assertEquals("hello", result)
    }

    @Test
    fun `StringJsonDeserializer returns null for null element`() {
        val deserializer = StringJsonDeserializer()
        val json = GSON.toJsonTree(null as String?)
        val result = deserializer.deserialize(json, String::class.java, mockContext)
        assertNull(result)
    }

    @Test
    fun `StringJsonDeserializer converts object to toString`() {
        val deserializer = StringJsonDeserializer()
        val json = GSON.toJsonTree(mapOf("a" to 1))
        val result = deserializer.deserialize(json, String::class.java, mockContext)
        assertEquals("{\"a\":1}", result)
    }

    @Test
    fun `IntJsonDeserializer extracts int from number primitive`() {
        val deserializer = IntJsonDeserializer()
        val json = GSON.toJsonTree(42)
        val result = deserializer.deserialize(json, Int::class.java, mockContext)
        assertEquals(42, result)
    }

    @Test
    fun `IntJsonDeserializer returns null for non-number`() {
        val deserializer = IntJsonDeserializer()
        val json = GSON.toJsonTree("not a number")
        val result = deserializer.deserialize(json, Int::class.java, mockContext)
        assertNull(result)
    }

    @Test
    fun `IntJsonDeserializer returns null for object`() {
        val deserializer = IntJsonDeserializer()
        val json = GSON.toJsonTree(emptyMap<String, Any>())
        val result = deserializer.deserialize(json, Int::class.java, mockContext)
        assertNull(result)
    }

    @Test
    fun `MapDeserializerDoubleAsIntFix preserves string values`() {
        val deserializer = MapDeserializerDoubleAsIntFix()
        val json = GSON.toJsonTree(mapOf("name" to "Alice"))
        val result = deserializer.deserialize(json, object : TypeToken<Map<String, Any?>>() {}.type, mockContext)
        assertEquals("Alice", result?.get("name"))
    }

    @Test
    fun `MapDeserializerDoubleAsIntFix converts integer-like doubles to Long`() {
        val deserializer = MapDeserializerDoubleAsIntFix()
        val json = GSON.toJsonTree(mapOf("count" to 3.0))
        val result = deserializer.deserialize(json, object : TypeToken<Map<String, Any?>>() {}.type, mockContext)
        // 3.0 → ceil(3.0) == 3.0 → num.toLong() → Long
        assertTrue(result?.get("count") is Long)
        assertEquals(3L, result?.get("count"))
    }

    @Test
    fun `MapDeserializerDoubleAsIntFix preserves actual doubles`() {
        val deserializer = MapDeserializerDoubleAsIntFix()
        val json = GSON.toJsonTree(mapOf("pi" to 3.14159))
        val result = deserializer.deserialize(json, object : TypeToken<Map<String, Any?>>() {}.type, mockContext)
        // 3.14159 → ceil(3.14159) == 4.0 != 3.0 → stays double
        assertTrue(result?.get("pi") is Double)
    }

    @Test
    fun `MapDeserializerDoubleAsIntFix handles boolean values`() {
        val deserializer = MapDeserializerDoubleAsIntFix()
        val json = GSON.toJsonTree(mapOf("active" to true))
        val result = deserializer.deserialize(json, object : TypeToken<Map<String, Any?>>() {}.type, mockContext)
        assertEquals(true, result?.get("active"))
    }

    @Test
    fun `MapDeserializerDoubleAsIntFix handles null values`() {
        val deserializer = MapDeserializerDoubleAsIntFix()
        val json = GSON.toJsonTree(mapOf("empty" to null as String?))
        val result = deserializer.deserialize(json, object : TypeToken<Map<String, Any?>>() {}.type, mockContext)
        assertNull(result?.get("empty"))
    }

    @Test
    fun `MapDeserializerDoubleAsIntFix handles nested objects`() {
        val deserializer = MapDeserializerDoubleAsIntFix()
        val json = GSON.toJsonTree(mapOf("nested" to mapOf("key" to "val", "num" to 10)))
        val result = deserializer.deserialize(json, object : TypeToken<Map<String, Any?>>() {}.type, mockContext)
        val nested = result?.get("nested") as Map<*, *>
        assertEquals("val", nested["key"])
        assertEquals(10L, nested["num"])
    }

    @Test
    fun `MapDeserializerDoubleAsIntFix handles nested arrays`() {
        val deserializer = MapDeserializerDoubleAsIntFix()
        val json = GSON.toJsonTree(mapOf("items" to listOf(1, 2, 3)))
        val result = deserializer.deserialize(json, object : TypeToken<Map<String, Any?>>() {}.type, mockContext)
        val items = result?.get("items") as List<*>
        assertEquals(3, items.size)
    }
}
