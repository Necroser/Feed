package com.example.feed.ui.feed.adapter.registry

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.feed.core.base.BaseViewHolder
import com.example.feed.data.model.FeedItem

object CardRegistry {

    private val delegates = mutableMapOf<Int, CardDelegate>()

    fun register(delegate: CardDelegate) {
        delegates[delegate.getItemViewType()] = delegate
    }

    fun getDelegate(viewType: Int): CardDelegate? {
        return delegates[viewType]
    }

    fun createViewHolder(parent: ViewGroup, viewType: Int, recyclerView: RecyclerView?): BaseViewHolder {
        val delegate = delegates[viewType]
            ?: throw IllegalArgumentException("No delegate found for type: $viewType")
        return delegate.onCreateViewHolder(parent, recyclerView)
    }

    fun bindViewHolder(holder: BaseViewHolder, item: FeedItem, onLongClick: (FeedItem) -> Unit) {
        val delegate = delegates[item.type]
            ?: throw IllegalArgumentException("No delegate found for type: ${item.type}")
        delegate.onBindViewHolder(holder, item)
        holder.itemView.setOnLongClickListener {
            onLongClick(item)
            true
        }
    }
}