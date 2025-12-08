package com.example.feed.app

import android.app.Application
import android.content.Context
import com.example.feed.core.video.VideoCacheManager

/**
 * Application entry
 */
class FeedApplication : Application() {

    companion object {
        lateinit var context: Context
    }

    override fun onCreate() {
        super.onCreate()
        context = applicationContext

        VideoCacheManager.init(this)
    }
}