package com.example.feed.data.repository

import com.example.feed.data.model.FeedItem
import com.example.feed.data.source.local.MockService
import com.example.feed.data.source.remote.RemoteProvider
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay


class FeedRepository {

    companion object {
        const val MOCK_DELAY = 1000L
    }

    suspend fun getTextFromRemote(itemCount: Int): List<FeedItem> {
        return RemoteProvider.getTextItems(itemCount)
    }

    suspend fun getImageFromRemote(itemCount: Int): List<FeedItem> {
        return RemoteProvider.getImageItems(itemCount)
    }

    suspend fun getRandomFromRemote(itemCount: Int): List<FeedItem> = coroutineScope {
        val textCount = (0..itemCount).random()
        val imageCount = itemCount - textCount
        val textItems = async { RemoteProvider.getTextItems(textCount) }
        val imageItems = async { RemoteProvider.getImageItems(imageCount) }
        textItems.await() + imageItems.await()
    }

    suspend fun getVideoFromMock(itemCount: Int): List<FeedItem> {
        delay(MOCK_DELAY)
        return MockService.getVideoItems(itemCount)
    }

    suspend fun getRandomFromMock(itemCount: Int): List<FeedItem> {
        delay(MOCK_DELAY)
        val textCount = (0..itemCount).random()
        val imageCount = itemCount - textCount
        return MockService.getTextItems(textCount) + MockService.getImageItems(imageCount)
    }
}