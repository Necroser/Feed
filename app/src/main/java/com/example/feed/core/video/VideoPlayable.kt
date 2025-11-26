package com.example.feed.core.video

import android.view.View

/**
 *
 */
interface VideoPlayable {
    fun play()
    fun pause()
    fun getPlayerView(): View
    fun isPlaying(): Boolean
}
