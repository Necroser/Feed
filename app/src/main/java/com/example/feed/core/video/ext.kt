package com.example.feed.core.video

import androidx.recyclerview.widget.RecyclerView
import com.example.feed.R

fun RecyclerView.enableAutoPlay() {
    if (getTag(R.id.id_auto_play_manager) == null) {
        val manager = VideoAutoPlayManager(this)
        manager.attach()
        setTag(R.id.id_auto_play_manager, manager)
    }
}