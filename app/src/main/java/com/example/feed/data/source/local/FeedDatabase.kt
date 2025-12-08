package com.example.feed.data.source.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.feed.data.model.FeedEntity

@Database(entities = [FeedEntity::class], version = 1, exportSchema = false)
abstract class FeedDatabase : RoomDatabase() {

    abstract fun feedDao(): FeedDao

    companion object {

        @Volatile
        private var instance: FeedDatabase? = null

        fun getDatabase(context: Context): FeedDatabase {
            return instance ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FeedDatabase::class.java,
                    "feed_database"
                ).build()
                this.instance = instance
                instance
            }

        }
    }
}