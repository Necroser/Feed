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

    /**
     * 有效曝光回调。
     *
     * 当卡片可见比例持续达到阈值（默认 50%）并累计停留时长达到阈值（默认 1s）时触发，
     * 且在一个「可见周期」内仅回调一次，用于业务侧的曝光埋点上报。
     *
     * @param item 曝光的卡片
     * @param durationMs 从满足可见阈值到判定为有效曝光时累计的真实停留时长（不含后台时间）
     */
    fun onValidExpose(item: FeedItem, durationMs: Long) {}
}
