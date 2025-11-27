package com.example.feed.data.model

import java.io.Serializable

/**
 * Data class for feed item.
 *
 * @param id the unique id of the item
 * @param type the type of the card
 * @param spanSize the span size of the item, could be 1 or 2
 * @param title the title of the item
 * @param content the content of the item
 * @param imageUrl the image url of the item, only available when type is TYPE_IMAGE
 */
data class FeedItem(
    val id: String,
    val type: Int,
    val spanSize: Int = 1,
    val title: String,
    val content: String? = null,
    val imageUrl: String? = null,
    val videoUrl: String? = null
) : Serializable {
    companion object {
        const val TYPE_TEXT = 0
        const val TYPE_IMAGE = 1
        const val TYPE_VIDEO = 2
    }

    fun toEntity() = FeedEntity(id, type, spanSize, title, content, imageUrl, videoUrl)
}