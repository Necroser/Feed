package com.example.feed.data.repository

import com.example.feed.data.model.FeedItem
import com.example.feed.data.source.remote.MockService

class FeedRepository {
    private val remoteService = MockService()

    suspend fun getFeedList(itemCount: Int): List<FeedItem> {
        return remoteService.getFeedList(itemCount)
    }
}