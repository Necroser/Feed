package com.example.feed.core.video

import androidx.recyclerview.widget.RecyclerView

fun RecyclerView.enableAutoPlay() = addOnScrollListener(VideoAutoPlayManager())