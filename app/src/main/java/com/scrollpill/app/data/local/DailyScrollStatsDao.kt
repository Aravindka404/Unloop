package com.scrollpill.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyScrollStatsDao {
    @Query("SELECT * FROM daily_scroll_stats WHERE date = :date LIMIT 1")
    fun getByDate(date: String): Flow<DailyScrollStats?>

    @Query("SELECT * FROM daily_scroll_stats WHERE date >= :startDate ORDER BY date ASC")
    fun getSince(startDate: String): Flow<List<DailyScrollStats>>

    @Query("SELECT * FROM daily_scroll_stats ORDER BY date DESC LIMIT :limit")
    fun getRecent(limit: Int): Flow<List<DailyScrollStats>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfNotExists(stats: DailyScrollStats)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(stats: DailyScrollStats)

    @Query("""
        UPDATE daily_scroll_stats 
        SET instagramReels = instagramReels + :count
        WHERE date = :date
    """)
    suspend fun incrementInstagramReels(date: String, count: Int = 1)

    @Query("""
        UPDATE daily_scroll_stats 
        SET youtubeShorts = youtubeShorts + :count 
        WHERE date = :date
    """)
    suspend fun incrementYoutubeShorts(date: String, count: Int = 1)

    @Query("""
        UPDATE daily_scroll_stats 
        SET instagramWatchTimeMs = instagramWatchTimeMs + :durationMs 
        WHERE date = :date
    """)
    suspend fun addInstagramWatchTime(date: String, durationMs: Long)

    @Query("""
        UPDATE daily_scroll_stats 
        SET youtubeWatchTimeMs = youtubeWatchTimeMs + :durationMs 
        WHERE date = :date
    """)
    suspend fun addYoutubeWatchTime(date: String, durationMs: Long)
}
