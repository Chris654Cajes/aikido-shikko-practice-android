package com.shikko.detector.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ShikkoDao {

    // Sessions
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ShikkoSession): Long

    @Update
    suspend fun updateSession(session: ShikkoSession)

    @Query("SELECT * FROM shikko_sessions ORDER BY timestamp DESC")
    fun getAllSessions(): Flow<List<ShikkoSession>>

    @Query("SELECT * FROM shikko_sessions ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentSessions(limit: Int = 20): Flow<List<ShikkoSession>>

    @Query("SELECT * FROM shikko_sessions WHERE id = :id")
    suspend fun getSessionById(id: Long): ShikkoSession?

    @Query("DELETE FROM shikko_sessions WHERE id = :id")
    suspend fun deleteSession(id: Long)

    @Query("SELECT COUNT(*) FROM shikko_sessions")
    suspend fun getTotalSessionCount(): Int

    @Query("SELECT SUM(correctReps) FROM shikko_sessions")
    suspend fun getTotalCorrectReps(): Int?

    @Query("SELECT SUM(incorrectReps) FROM shikko_sessions")
    suspend fun getTotalIncorrectReps(): Int?

    @Query("SELECT AVG(averageScore) FROM shikko_sessions")
    suspend fun getOverallAverageScore(): Float?

    @Query("SELECT * FROM shikko_sessions ORDER BY averageScore DESC LIMIT 1")
    suspend fun getBestSession(): ShikkoSession?

    @Query("SELECT SUM(durationSeconds) FROM shikko_sessions")
    suspend fun getTotalPracticeSeconds(): Int?

    // Events
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: ShikkoEvent): Long

    @Query("SELECT * FROM shikko_events WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    suspend fun getEventsForSession(sessionId: Long): List<ShikkoEvent>

    @Query("DELETE FROM shikko_events WHERE sessionId = :sessionId")
    suspend fun deleteEventsForSession(sessionId: Long)

    @Query("""
        SELECT * FROM shikko_sessions 
        WHERE timestamp >= :startTime AND timestamp <= :endTime 
        ORDER BY timestamp DESC
    """)
    fun getSessionsInRange(startTime: Long, endTime: Long): Flow<List<ShikkoSession>>
}
