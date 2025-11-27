package com.example.feed.data.repository

import android.util.Log
import com.example.feed.app.FeedApplication
import com.example.feed.data.model.FeedItem
import com.example.feed.data.source.local.FeedDatabase
import com.example.feed.data.source.local.MockService
import com.example.feed.data.source.remote.RemoteProvider
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay


class FeedRepository {

    companion object {
        const val TAG = "FeedRepository"
        const val MOCK_DELAY = 1000L
    }

    private val localDao = FeedDatabase.getDatabase(FeedApplication.context).feedDao()

    suspend fun getTextFromRemote(itemCount: Int): List<FeedItem> {
        return RemoteProvider.getTextItems(itemCount)
    }

    suspend fun getImageFromRemote(itemCount: Int): List<FeedItem> {
        return RemoteProvider.getImageItems(itemCount)
    }

    suspend fun getRandomFromRemote(itemCount: Int): List<FeedItem> = coroutineScope {
        val p1 = (0..itemCount).random()
        val p2 = (0..itemCount).random()
        val textCount = p1 - 0
        val imageCount = p2 - p1
        val videoCount = itemCount - p2
        val textItems = async { RemoteProvider.getTextItems(textCount) }
        val imageItems = async { RemoteProvider.getImageItems(imageCount) }
        val videoItems = async { MockService.getVideoItems(videoCount) }
        textItems.await() + imageItems.await() + videoItems.await()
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

    // using local cache strategy
    suspend fun getFeedList(itemCount: Int): List<FeedItem> {
        try {
            val remoteData = getRandomFromRemote(itemCount)
            localDao.clearAll()
            localDao.insertFeedList(remoteData.map { it.toEntity() })
            return remoteData
        } catch (t: Throwable) {
            val localData = localDao.getAll().map { it.toItem() }.shuffled()
            if (localData.isNotEmpty()) {
                Log.d(TAG, "get items from local cache")
                return localData
            } else {
                throw t
            }
        }
    }
}