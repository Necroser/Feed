package com.example.feed.app

import android.app.Application
import android.content.Context

class FeedApplication : Application() {

    companion object {
        lateinit var context: Context
    }

    override fun onCreate() {
        super.onCreate()
        context = applicationContext
    }
}