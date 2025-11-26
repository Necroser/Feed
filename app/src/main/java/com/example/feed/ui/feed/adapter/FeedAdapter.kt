package com.example.feed.ui.feed.adapter

import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import com.example.feed.core.base.BaseViewHolder
import com.example.feed.data.model.FeedItem
import com.example.feed.ui.feed.adapter.registry.CardRegistry

class FeedAdapter(private val onLongClick: (FeedItem) -> Unit) :
    ListAdapter<FeedItem, BaseViewHolder>(FeedDiffCallback()) {

    var isDebugMode = false

    override fun getItemViewType(position: Int): Int {
        return getItem(position).type
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        return CardRegistry.createViewHolder(parent, viewType)
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        CardRegistry.bindViewHolder(holder, getItem(position), onLongClick)
        holder.setDebugMode(isDebugMode)
    }

}