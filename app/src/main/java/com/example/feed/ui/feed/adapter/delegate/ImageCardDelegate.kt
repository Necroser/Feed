package com.example.feed.ui.feed.adapter.delegate

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.feed.card.annotation.FeedCard
import com.example.feed.core.base.BaseViewHolder
import com.example.feed.data.model.FeedItem
import com.example.feed.ui.feed.adapter.registry.CardDelegate
import com.example.feed.ui.feed.viewholder.ImageCardViewHolder

@FeedCard(viewType = FeedItem.TYPE_IMAGE)
class ImageCardDelegate : CardDelegate {
    override fun getItemViewType() = FeedItem.TYPE_IMAGE

    override fun onCreateViewHolder(parent: ViewGroup, recyclerView: RecyclerView?) = ImageCardViewHolder.create(parent, recyclerView)

    override fun onBindViewHolder(holder: BaseViewHolder, item: FeedItem) {
        (holder as ImageCardViewHolder).bind(item)
    }
}