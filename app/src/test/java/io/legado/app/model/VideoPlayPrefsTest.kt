package io.legado.app.model

import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class VideoPlayPrefsTest {

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor
    private lateinit var prefs: VideoPlayPrefs

    @Before
    fun setUp() {
        sharedPreferences = mock()
        editor = mock()
        whenever(sharedPreferences.edit()).thenReturn(editor)
        whenever(editor.putBoolean(any(), any())).thenReturn(editor)
        whenever(editor.putInt(any(), any())).thenReturn(editor)
        prefs = VideoPlayPrefs(sharedPreferences)
    }

    //region autoPlay

    @Test
    fun `autoPlay defaults to true`() {
        whenever(sharedPreferences.getBoolean("autoPlay", true)).thenReturn(true)
        assertEquals(true, prefs.autoPlay)
    }

    @Test
    fun `autoPlay can be set to false`() {
        whenever(sharedPreferences.getBoolean("autoPlay", true)).thenReturn(false)
        prefs.autoPlay = false
        verify(editor).putBoolean("autoPlay", false)
        verify(editor).apply()
        assertEquals(false, prefs.autoPlay)
    }

    //endregion

    //region startFull

    @Test
    fun `startFull defaults to false`() {
        whenever(sharedPreferences.getBoolean("startFull", false)).thenReturn(false)
        assertEquals(false, prefs.startFull)
    }

    @Test
    fun `startFull can be set to true`() {
        whenever(sharedPreferences.getBoolean("startFull", false)).thenReturn(true)
        prefs.startFull = true
        verify(editor).putBoolean("startFull", true)
        verify(editor).apply()
        assertEquals(true, prefs.startFull)
    }

    //endregion

    //region longPressSpeed

    @Test
    fun `longPressSpeed defaults to 30`() {
        whenever(sharedPreferences.getInt("longPressSpeed", 30)).thenReturn(30)
        assertEquals(30, prefs.longPressSpeed)
    }

    @Test
    fun `longPressSpeed can be set`() {
        whenever(sharedPreferences.getInt("longPressSpeed", 30)).thenReturn(50)
        prefs.longPressSpeed = 50
        verify(editor).putInt("longPressSpeed", 50)
        verify(editor).apply()
        assertEquals(50, prefs.longPressSpeed)
    }

    //endregion

    //region fullBottomProgressBar

    @Test
    fun `fullBottomProgressBar defaults to true`() {
        whenever(sharedPreferences.getBoolean("fullBottomProgressBar", true)).thenReturn(true)
        assertEquals(true, prefs.fullBottomProgressBar)
    }

    @Test
    fun `fullBottomProgressBar can be set to false`() {
        whenever(sharedPreferences.getBoolean("fullBottomProgressBar", true)).thenReturn(false)
        prefs.fullBottomProgressBar = false
        verify(editor).putBoolean("fullBottomProgressBar", false)
        verify(editor).apply()
        assertEquals(false, prefs.fullBottomProgressBar)
    }

    //endregion
}
