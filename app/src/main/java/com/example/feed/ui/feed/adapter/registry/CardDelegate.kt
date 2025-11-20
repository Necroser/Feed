package com.example.feed.ui.feed.adapter.registry

import android.view.ViewGroup
import com.example.feed.core.base.BaseViewHolder
import com.example.feed.data.model.FeedItem

interface CardDelegate {

    fun getItemViewType(): Int

    fun onCreateViewHolder(parent: ViewGroup): BaseViewHolder

    fun onBindViewHolder(holder: BaseViewHolder, item: FeedItem)
}