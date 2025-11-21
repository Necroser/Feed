package com.example.feed.data.source.remote

import com.example.feed.data.model.FeedItem
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.UUID

object RemoteProvider {

    private val gson: Gson = GsonBuilder().create()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://fakerapi.it/")
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    private val api: FakerApiService = retrofit.create(FakerApiService::class.java)

    suspend fun getTextItems(itemCount: Int): List<FeedItem> {
        return api.getTexts(itemCount).data.map { fakerText ->
            FeedItem(
                id = UUID.randomUUID().toString(),
                type = FeedItem.TYPE_TEXT,
                spanSize = (1..2).random(),
                title = fakerText.title,
                content = fakerText.content,
                imageUrl = null
            )
        }
    }

    suspend fun getImageItems(itemCount: Int): List<FeedItem> {
        return api.getImages(itemCount).data.map { fakerImage ->
            FeedItem(
                id = UUID.randomUUID().toString(),
                type = FeedItem.TYPE_IMAGE,
                spanSize = (1..2).random(),
                title = fakerImage.title,
                content = null,
                imageUrl = "https://picsum.photos/id/${(0..100).random()}/640/300"
            )
        }
    }
}