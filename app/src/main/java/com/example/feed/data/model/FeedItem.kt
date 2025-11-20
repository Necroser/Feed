package com.example.feed.data.model

import java.io.Serializable


data class FeedItem(
    val id: String,
    val type: Int,
    val spanSize: Int,
    val title: String?,
    val content: String?,
    val imageUrl: String?
) : Serializable {
    companion object {
        const val TYPE_TEXT = 0
        const val TYPE_IMAGE = 1
    }
}