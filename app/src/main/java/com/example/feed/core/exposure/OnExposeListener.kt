package com.example.feed.core.exposure

/**
 * Listener for exposure events.
 */
interface OnExposeListener {


    /**
     * Called when the item is exposed.
     */
    fun onExpose(position: Int) {}

    /**
     * Called when the item is half exposed.
     */
    fun onHalfExpose(position: Int) {}

    /**
     * Called when the item is fully exposed.
     */
    fun onFullExpose(position: Int) {}

    /**
     * Called when the item is no longer exposed.
     */
    fun onDisappear(position: Int) {}
}