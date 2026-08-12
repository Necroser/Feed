package com.example.feed.ui.feed.adapter.delegate

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.feed.card.annotation.FeedCard
import com.example.feed.core.base.BaseViewHolder
import com.example.feed.data.model.FeedItem
import com.example.feed.ui.feed.adapter.registry.CardDelegate
import com.example.feed.ui.feed.viewholder.TextCardViewHolder

@FeedCard(viewType = FeedItem.TYPE_TEXT)
class TextCardDelegate : CardDelegate {
    override fun getItemViewType() = FeedItem.TYPE_TEXT

    override fun onCreateViewHolder(parent: ViewGroup, recyclerView: RecyclerView?) =
        TextCardViewHolder.create(parent, recyclerView)

    override fun onBindViewHolder(holder: BaseViewHolder, item: FeedItem) {
        (holder as TextCardViewHolder).bind(item)
    }
}