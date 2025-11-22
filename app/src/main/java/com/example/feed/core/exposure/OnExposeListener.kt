package com.example.feed.core.exposure

interface OnExposeListener {
    /**
     * Listener for exposure events.
     *
     * @param position The position of the item in the list.
     */

    fun onExpose(position: Int) {}

    fun onHalfExpose(position: Int) {}

    fun onFullExpose(position: Int) {}

    fun onDisappear(position: Int) {}
}