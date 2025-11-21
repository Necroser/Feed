package com.example.feed.data.source.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface FakerApiService {
    @GET("api/v2/texts")
    suspend fun getTexts(@Query("_quantity") quantity: Int = 20): FakerResponse<FakerText>

    @GET("api/v2/images")
    suspend fun getImages(@Query("_quantity") quantity: Int = 20): FakerResponse<FakerImage>
}