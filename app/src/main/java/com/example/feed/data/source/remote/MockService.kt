package com.example.feed.data.source.remote

import com.example.feed.data.model.FeedItem
import kotlinx.coroutines.delay
import java.util.UUID

class MockService {
    suspend fun getFeedList(itemCount: Int): List<FeedItem> {
        delay(1000)

        val list = mutableListOf<FeedItem>()
        repeat(itemCount) {
            list.add(FeedItem(
                id = UUID.randomUUID().toString(),
                spanSize = (1..2).random(),
                title = "card example",
                content = "this is a card ".repeat(10),
                type = FeedItem.TYPE_TEXT,
                imageUrl = null
            ))
        }
        return list
    }
}