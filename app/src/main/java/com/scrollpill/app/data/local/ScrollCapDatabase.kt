package com.scrollpill.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [DailyScrollStats::class], version = 1, exportSchema = false)
abstract class ScrollCapDatabase : RoomDatabase() {
    abstract fun dailyScrollStatsDao(): DailyScrollStatsDao

    companion object {
        @Volatile
        private var INSTANCE: ScrollCapDatabase? = null

        fun getInstance(context: Context): ScrollCapDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ScrollCapDatabase::class.java,
                    "scrollcap.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
