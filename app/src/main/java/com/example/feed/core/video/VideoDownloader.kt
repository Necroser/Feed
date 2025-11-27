package com.example.feed.core.video

import android.content.Context
import com.example.feed.app.FeedApplication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL

object VideoDownloader {

    private fun getFileName(url: String) = "video_${url.hashCode()}.mp4"

    fun getCacheFile(url: String): File {
        val dir = File(FeedApplication.context.cacheDir, "videos")
        if (!dir.exists()) {
            dir.mkdir()
        }
        return File(dir, getFileName(url))
    }

    fun isCached(url: String): Boolean {
        val file = getCacheFile(url)
        return file.exists() && file.length() > 0
    }

    suspend fun downloadVideo(url: String) = withContext(Dispatchers.IO) {
        if (isCached(url)) {
            return@withContext
        }

        try {
            val videoFile = getCacheFile(url)
            val tempFile = File(videoFile.parent, "${videoFile.name}.temp")
            URL(url).openStream().use { input ->
                tempFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            tempFile.renameTo(videoFile)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}