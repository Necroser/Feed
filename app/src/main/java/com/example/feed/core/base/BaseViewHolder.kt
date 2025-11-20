package com.example.feed.core.base

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.example.feed.data.model.FeedItem

abstract class BaseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    abstract fun bind(item: FeedItem)
}