package com.scrollpill.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_scroll_stats")
data class DailyScrollStats(
    @PrimaryKey
    val date: String, // yyyy-MM-dd
    val instagramReels: Int = 0,
    val youtubeShorts: Int = 0,
    val instagramWatchTimeMs: Long = 0L,
    val youtubeWatchTimeMs: Long = 0L,
) {
    val totalReels: Int get() = instagramReels + youtubeShorts
    val totalWatchTimeMs: Long get() = instagramWatchTimeMs + youtubeWatchTimeMs
    val totalWatchTimeMinutes: Int get() = (totalWatchTimeMs / 60_000).toInt()
}
