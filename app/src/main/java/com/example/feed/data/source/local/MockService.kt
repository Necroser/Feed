package com.example.feed.data.source.local

import com.example.feed.data.model.FeedItem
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
}