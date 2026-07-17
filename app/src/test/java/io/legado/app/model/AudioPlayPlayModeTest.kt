package io.legado.app.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AudioPlayPlayModeTest {

    @Test
    fun `LIST_END_STOP next returns SINGLE_LOOP`() {
        assertEquals(AudioPlayPlayMode.SINGLE_LOOP, AudioPlayPlayMode.LIST_END_STOP.next())
    }

    @Test
    fun `SINGLE_LOOP next returns RANDOM`() {
        assertEquals(AudioPlayPlayMode.RANDOM, AudioPlayPlayMode.SINGLE_LOOP.next())
    }

    @Test
    fun `RANDOM next returns LIST_LOOP`() {
        assertEquals(AudioPlayPlayMode.LIST_LOOP, AudioPlayPlayMode.RANDOM.next())
    }

    @Test
    fun `LIST_LOOP next returns LIST_END_STOP`() {
        assertEquals(AudioPlayPlayMode.LIST_END_STOP, AudioPlayPlayMode.LIST_LOOP.next())
    }

    @Test
    fun `next() cycles through all modes`() {
        var mode = AudioPlayPlayMode.LIST_END_STOP
        val visited = mutableListOf(mode)
        repeat(4) {
            mode = mode.next()
            visited.add(mode)
        }
        assertEquals(5, visited.size)
        assertEquals(AudioPlayPlayMode.LIST_END_STOP, visited[0])
        assertEquals(AudioPlayPlayMode.SINGLE_LOOP, visited[1])
        assertEquals(AudioPlayPlayMode.RANDOM, visited[2])
        assertEquals(AudioPlayPlayMode.LIST_LOOP, visited[3])
        assertEquals(AudioPlayPlayMode.LIST_END_STOP, visited[4])
    }

    @Test
    fun `entries has correct size`() {
        assertEquals(4, AudioPlayPlayMode.entries.size)
    }

    @Test
    fun `entries ordinals are sequential`() {
        assertEquals(0, AudioPlayPlayMode.LIST_END_STOP.ordinal)
        assertEquals(1, AudioPlayPlayMode.SINGLE_LOOP.ordinal)
        assertEquals(2, AudioPlayPlayMode.RANDOM.ordinal)
        assertEquals(3, AudioPlayPlayMode.LIST_LOOP.ordinal)
    }
}
