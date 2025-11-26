package com.example.feed.ui.feed.adapter.delegate

import android.view.ViewGroup
import com.example.feed.core.base.BaseViewHolder
import com.example.feed.data.model.FeedItem
import com.example.feed.ui.feed.adapter.registry.CardDelegate
import com.example.feed.ui.feed.viewholder.VideoCardViewHolder

class VideoCardDelegate : CardDelegate {
    override fun getItemViewType() = FeedItem.TYPE_VIDEO

    override fun onCreateViewHolder(parent: ViewGroup) = VideoCardViewHolder.create(parent)

    override fun onBindViewHolder(holder: BaseViewHolder, item: FeedItem) {
        (holder as VideoCardViewHolder).bind(item)
    }
}