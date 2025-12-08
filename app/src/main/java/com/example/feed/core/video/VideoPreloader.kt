package com.example.feed.core.video

import androidx.core.net.toUri
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.cache.CacheWriter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

object VideoPreloader {

    const val PRELOAD_SIZE = 1024 * 1024L

    private val preloadJobs = mutableMapOf<String, Job>()
    private val cachedUrls = mutableSetOf<String>()

    fun preloadVideo(url: String, scope: CoroutineScope) {
        if (url.isEmpty() || cachedUrls.contains(url) || preloadJobs.containsKey(url)) {
            return
        }

        val job = scope.launch {
            try {
                cachedUrls.add(url)

                val dataSpec = DataSpec.Builder()
                    .setUri(url.toUri())
                    .setLength(PRELOAD_SIZE)
                    .build()
                val dataSource = VideoCacheManager.getCacheDataSourceFactory().createDataSource()
                val cacheWriter = CacheWriter(dataSource, dataSpec, ByteArray(64 * 1024), null)
                cacheWriter.cache()
            } catch (e: Exception) {
                if (e !is CancellationException) {
                    cachedUrls.remove(url)
                }
            } finally {
                preloadJobs.remove(url)
            }
        }

        preloadJobs[url] = job
    }

    fun cancelAll() {
        preloadJobs.forEach { it.value.cancel() }
        preloadJobs.clear()
    }
}