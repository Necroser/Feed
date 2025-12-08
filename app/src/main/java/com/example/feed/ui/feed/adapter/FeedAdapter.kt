package com.example.feed.ui.feed.adapter

import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.feed.core.base.BaseViewHolder
import com.example.feed.data.model.FeedItem
import com.example.feed.ui.feed.adapter.registry.CardRegistry
import com.example.feed.ui.feed.viewholder.VideoCardViewHolder

class FeedAdapter(private val onLongClick: (FeedItem) -> Unit) :
    ListAdapter<FeedItem, BaseViewHolder>(FeedDiffCallback()) {

    var isDebugMode = false
    var recyclerView: RecyclerView? = null

    override fun getItemViewType(position: Int): Int {
        return getItem(position).type
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        return CardRegistry.createViewHolder(parent, viewType, recyclerView)
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        CardRegistry.bindViewHolder(holder, getItem(position), onLongClick)
        holder.setDebugMode(isDebugMode)
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        this.recyclerView = recyclerView
    }

    override fun onViewRecycled(holder: BaseViewHolder) {
        super.onViewRecycled(holder)
        if (holder is VideoCardViewHolder) {
            holder.releasePlayer()
        }
    }

}