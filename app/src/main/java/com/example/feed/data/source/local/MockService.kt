package com.example.feed.data.source.local

import com.example.feed.app.FeedApplication
import com.example.feed.data.model.FeedItem
import org.json.JSONArray
import java.util.UUID

object MockService {
    fun getTextItems(itemCount: Int): List<FeedItem> = mutableListOf<FeedItem>().apply {
        repeat(itemCount) {
            this.add(FeedItem(
                id = UUID.randomUUID().toString(),
                type = FeedItem.TYPE_TEXT,
                spanSize = (1..2).random(),
                title = "Text Title",
                content = "content".repeat(10),
                imageUrl = null
            ))
        }
    }

    fun getImageItems(itemCount: Int): List<FeedItem> = mutableListOf<FeedItem>().apply {
        repeat(itemCount) {
            this.add(FeedItem(
                id = UUID.randomUUID().toString(),
                type = FeedItem.TYPE_IMAGE,
                spanSize = (1..2).random(),
                title = "Image Title",
                content = null,
                imageUrl = "https://picsum.photos/id/${(0..100).random()}/640/300"
            ))
        }
    }

    fun getVideoItems(itemCount: Int): List<FeedItem> = mutableListOf<FeedItem>().apply {
        val jsonData = FeedApplication.context.assets.open("videos.json")
            .bufferedReader()
            .use { it.readText() }
        val videoList = getVideoFromJSON(jsonData)
        return List(itemCount) { videoList.random() }
    }

    private fun getVideoFromJSON(jsonData: String): List<FeedItem> {
        val jsonArray = JSONArray(jsonData)
        val result = mutableListOf<FeedItem>()
        for (i in 0 until jsonArray.length()) {
            val jsonObject = jsonArray.getJSONObject(i)
            result.add(FeedItem(
                id = UUID.randomUUID().toString(),
                type = FeedItem.TYPE_VIDEO,
                spanSize = 2,
                title = jsonObject.getString("title"),
                content = jsonObject.getString("description"),
                videoUrl = jsonObject.getString("videoUrl")
            ))
        }

        return result
    }
}