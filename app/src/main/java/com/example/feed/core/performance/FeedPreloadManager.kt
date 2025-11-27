package com.example.feed.core.performance

import android.content.Context
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.imageLoader
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.feed.core.video.VideoDownloader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FeedPreloadManager(
    val context: Context,
    val getImageUrl: (Int) -> String?,
    val getVideoUrl: (Int) -> String?
) : RecyclerView.OnScrollListener() {

    companion object {
        const val PRELOAD_AMOUNT = 5
    }

    private val preloadCache = mutableSetOf<String>()

    override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
        if (dy < 0) {
            return
        }

        val layoutManager = recyclerView.layoutManager as LinearLayoutManager
        val lastPos = layoutManager.findLastVisibleItemPosition()
        val startPos = lastPos + 1
        val endPos = (startPos + PRELOAD_AMOUNT).coerceAtMost(layoutManager.itemCount - 1)
        if (startPos > endPos) {
            return
        }

        for (pos in startPos..endPos) {
            getImageUrl(pos)?.let { preloadImage(it) }
            getVideoUrl(pos)?.let { preloadVideo(it) }
        }
    }

    private fun preloadImage(url: String) {
        if (preloadCache.contains(url)) {
            return
        }
        preloadCache.add(url)

        val request = ImageRequest.Builder(context)
            .data(url)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .build()
        context.imageLoader.enqueue(request)
    }

    private fun preloadVideo(url: String) {
        if (url.isEmpty() || preloadCache.contains(url)) {
            return
        }
        preloadCache.add(url)

        CoroutineScope(Dispatchers.IO).launch {
            VideoDownloader.downloadVideo(url)
        }
    }

    fun clearCache() {
        preloadCache.clear()
    }
}