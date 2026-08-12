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

/**
 * Repository for feed items
 */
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

    /**
     * Randomly mixes text/image/video cards
     */
    suspend fun getRandomFromRemote(itemCount: Int): List<FeedItem> = coroutineScope {
        var p1 = (0..itemCount).random()
        var p2 = (0..itemCount).random()
        if (p1 > p2) {
            val temp = p1
            p1 = p2
            p2 = temp
        }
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

    /**
     * Remote-first loading with a local Mock fallback, so the feed can always
     * show something even when the network (fakerapi.it) is unavailable.
     */
    suspend fun getFeedOrDefault(itemCount: Int): List<FeedItem> {
        return try {
            getRandomFromRemote(itemCount)
        } catch (t: Throwable) {
            t.printStackTrace()
            Log.w(TAG, "remote load failed, fallback to local mock")
            getRandomFromMock(itemCount)
        }
    }

    /**
     * using local cache strategy
     */
    suspend fun getFeedList(itemCount: Int): List<FeedItem> {
        try {
            val remoteData = getRandomFromRemote(itemCount)
            localDao.clearAll()
            localDao.insertFeedList(remoteData.map { it.toEntity() })
            return remoteData
        } catch (t: Throwable) {
            t.printStackTrace()
            var localData = localDao.getAll().map { it.toItem() }.shuffled()
            localData = localData.subList(0, itemCount.coerceAtMost(localData.size))
            if (localData.isNotEmpty()) {
                Log.d(TAG, "get items from local cache")
                return localData
            } else {
                throw t
            }
        }
    }
}