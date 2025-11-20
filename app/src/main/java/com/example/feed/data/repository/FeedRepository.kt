package com.example.feed.data.repository

import com.example.feed.data.model.FeedItem
import com.example.feed.data.source.remote.RemoteProvider

class FeedRepository {

    suspend fun getTextFromRemote(itemCount: Int): List<FeedItem> {
        return RemoteProvider.getTextItems(itemCount)
    }

    suspend fun getImageFromRemote(itemCount: Int): List<FeedItem> {
        return RemoteProvider.getImageItems(itemCount)
    }

    suspend fun getRandomFromRemote(itemCount: Int): List<FeedItem> {
        val textCount = (0..itemCount).random()
        val imageCount = itemCount - textCount
        return (RemoteProvider.getTextItems(textCount) +
                RemoteProvider.getImageItems(imageCount)).shuffled()
    }
}