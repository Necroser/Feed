package com.example.feed.data.repository

import com.example.feed.data.model.FeedItem
import com.example.feed.data.source.remote.RemoteProvider

class FeedRepository {

    suspend fun getTextFromRemote(itemCount: Int): List<FeedItem> {
        return RemoteProvider.getTextItems(itemCount)
    }
}