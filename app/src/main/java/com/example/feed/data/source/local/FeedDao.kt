package com.example.feed.data.source.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.feed.data.model.FeedEntity

@Dao
interface FeedDao {

    @Query("select * from feed_items")
    suspend fun getAll(): List<FeedEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedList(items: List<FeedEntity>)

    @Query("delete from feed_items")
    suspend fun clearAll()
}