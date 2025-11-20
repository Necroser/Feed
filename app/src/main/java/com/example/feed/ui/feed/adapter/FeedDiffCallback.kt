package com.example.feed.ui.feed.adapter

import androidx.recyclerview.widget.DiffUtil
import com.example.feed.data.model.FeedItem

class FeedDiffCallback : DiffUtil.ItemCallback<FeedItem>() {

    override fun areItemsTheSame(oldItem: FeedItem, newItem: FeedItem): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: FeedItem, newItem: FeedItem): Boolean {
        return oldItem == newItem
    }
}