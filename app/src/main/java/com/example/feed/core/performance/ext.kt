package com.example.feed.core.performance

import android.content.Context
import androidx.recyclerview.widget.RecyclerView
import com.example.feed.R

fun RecyclerView.enablePreload(
    context: Context,
    getImageUrl: (Int) -> String?,
    getVideoUrl: (Int) -> String?
) {
    if (getTag(R.id.id_preload_manager) == null) {
        val manager = FeedPreloadManager(context, getImageUrl, getVideoUrl)
        addOnScrollListener(manager)
        setTag(R.id.id_preload_manager, manager)
    }
}

fun RecyclerView.disablePreload() {
    setTag(R.id.id_preload_manager, null)
}

fun RecyclerView.clearPreloadCache() {
    getTag(R.id.id_preload_manager)?.let {
        (it as FeedPreloadManager).clearCache()
    }
}