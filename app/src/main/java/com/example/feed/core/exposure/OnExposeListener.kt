package com.example.feed.core.exposure

import com.example.feed.data.model.FeedItem

/**
 * Listener for exposure events.
 */
interface OnExposeListener {


    /**
     * Called when the item is exposed.
     */
    fun onExpose(item: FeedItem) {}

    /**
     * Called when the item is half exposed.
     */
    fun onHalfExpose(item: FeedItem) {}

    /**
     * Called when the item is fully exposed.
     */
    fun onFullExpose(item: FeedItem) {}

    /**
     * Called when the item is no longer exposed.
     */
    fun onDisappear(item: FeedItem) {}
}