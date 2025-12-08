package com.example.feed.core.performance

import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.feed.R
import kotlinx.coroutines.CoroutineScope

fun RecyclerView.enablePreload(
    context: Context,
    scope: CoroutineScope,
    getImageUrl: (Int) -> String?,
    getVideoUrl: (Int) -> String?
) {
    if (getTag(R.id.id_feed_preload) == null) {
        val manager = FeedPreloadManager(context, scope, getImageUrl, getVideoUrl)
        addOnScrollListener(manager)
        setTag(R.id.id_feed_preload, manager)
    }
}

fun RecyclerView.disablePreload() {
    setTag(R.id.id_feed_preload, null)
}

fun RecyclerView.clearPreloadCache() {
    getTag(R.id.id_feed_preload)?.let {
        (it as FeedPreloadManager).clearCache()
    }
}

fun RecyclerView.preloadCard(context: Context, block: LayoutPreloadManager.() -> Unit) {
    if (getTag(R.id.id_card_preload) == null) {
        val manager = LayoutPreloadManager(context).apply {
            block()
        }
        addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    manager.replenish()
                }
            }
        })
        setTag(R.id.id_card_preload, manager)
    }
}

fun RecyclerView.clearCardPreload() {
    getTag(R.id.id_card_preload)?.let {
        (it as LayoutPreloadManager).clear()
    }
}

fun RecyclerView.inflate(layoutId: Int, root: ViewGroup, block: View.() -> Unit = {}): View? {
    getTag(R.id.id_card_preload)?.let {
        return (it as LayoutPreloadManager).inflate(layoutId, root, block)
    }
    return null
}