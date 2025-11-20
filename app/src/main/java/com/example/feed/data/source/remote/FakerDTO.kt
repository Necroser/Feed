package com.example.feed.data.source.remote

data class FakerResponse<T>(
    val status: String,
    val code: Int,
    val total: Int,
    val data: List<T>
)

data class FakerText(
    val title: String,
    val content: String,
)

data class FakerImage(
    val title: String,
    val url: String
)
