package io.legado.app.model

import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import androidx.core.content.edit
import splitties.init.appCtx

/**
 * 视频播放器偏好设置（SharedPreferences 封装）
 */
class VideoPlayPrefs(private val prefs: SharedPreferences) {
    /** 是否自动播放 **/
    var autoPlay: Boolean
        get() = prefs.getBoolean("autoPlay", true)
        set(value) { prefs.edit { putBoolean("autoPlay", value) } }

    /** 直接全屏，需先启用自动播放 **/
    var startFull: Boolean
        get() = prefs.getBoolean("startFull", false)
        set(value) { prefs.edit { putBoolean("startFull", value) } }

    /** 长按倍速 **/
    var longPressSpeed: Int
        get() = prefs.getInt("longPressSpeed", 30)
        set(value) { prefs.edit { putInt("longPressSpeed", value) } }

    /** 全屏底部进度条 **/
    var fullBottomProgressBar: Boolean
        get() = prefs.getBoolean("fullBottomProgressBar", true)
        set(value) { prefs.edit { putBoolean("fullBottomProgressBar", value) } }
}
