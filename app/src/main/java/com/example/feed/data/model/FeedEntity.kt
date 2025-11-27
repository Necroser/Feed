package com.example.feed.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "feed_items")
data class FeedEntity(
    @PrimaryKey
    val id: String,
    val type: Int,
    val spanSize: Int = 1,
    val title: String,
    val content: String? = null,
    val imageUrl: String? = null,
    val videoUrl: String? = null
) {
    fun toItem() = FeedItem(UUID.randomUUID().toString(), type, spanSize, title, content, imageUrl, videoUrl)
}
