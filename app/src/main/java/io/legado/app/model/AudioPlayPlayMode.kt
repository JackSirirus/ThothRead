package io.legado.app.model

import io.legado.app.R

/**
 * 音频播放模式
 */
enum class AudioPlayPlayMode(val iconRes: Int) {
    LIST_END_STOP(R.drawable.ic_play_mode_list_end_stop),
    SINGLE_LOOP(R.drawable.ic_play_mode_single_loop),
    RANDOM(R.drawable.ic_play_mode_random),
    LIST_LOOP(R.drawable.ic_play_mode_list_loop);

    fun next(): AudioPlayPlayMode {
        return when (this) {
            LIST_END_STOP -> SINGLE_LOOP
            SINGLE_LOOP -> RANDOM
            RANDOM -> LIST_LOOP
            LIST_LOOP -> LIST_END_STOP
        }
    }
}
