package com.shikko.detector.data

import kotlinx.coroutines.flow.Flow

class ShikkoRepository(private val dao: ShikkoDao) {

    fun getAllSessions(): Flow<List<ShikkoSession>> = dao.getAllSessions()
    fun getRecentSessions(limit: Int = 20): Flow<List<ShikkoSession>> = dao.getRecentSessions(limit)

    suspend fun startSession(): Long {
        val session = ShikkoSession()
        return dao.insertSession(session)
    }

    suspend fun endSession(
        sessionId: Long,
        durationSeconds: Int,
        correctReps: Int,
        incorrectReps: Int,
        averageScore: Float
    ) {
        val session = ShikkoSession(
            id = sessionId,
            durationSeconds = durationSeconds,
            correctReps = correctReps,
            incorrectReps = incorrectReps,
            averageScore = averageScore
        )
        dao.updateSession(session)
    }

    suspend fun logEvent(sessionId: Long, type: EventType, score: Float, feedback: String) {
        dao.insertEvent(ShikkoEvent(
            sessionId = sessionId,
            eventType = type,
            score = score,
            feedback = feedback
        ))
    }

    suspend fun getStats(): AppStats {
        return AppStats(
            totalSessions = dao.getTotalSessionCount(),
            totalCorrectReps = dao.getTotalCorrectReps() ?: 0,
            totalIncorrectReps = dao.getTotalIncorrectReps() ?: 0,
            overallAccuracy = run {
                val correct = dao.getTotalCorrectReps() ?: 0
                val total = correct + (dao.getTotalIncorrectReps() ?: 0)
                if (total > 0) (correct.toFloat() / total) * 100f else 0f
            },
            averageScore = dao.getOverallAverageScore() ?: 0f,
            bestSession = dao.getBestSession(),
            totalPracticeSeconds = dao.getTotalPracticeSeconds() ?: 0
        )
    }

    suspend fun deleteSession(id: Long) {
        dao.deleteEventsForSession(id)
        dao.deleteSession(id)
    }
}

data class AppStats(
    val totalSessions: Int,
    val totalCorrectReps: Int,
    val totalIncorrectReps: Int,
    val overallAccuracy: Float,
    val averageScore: Float,
    val bestSession: ShikkoSession?,
    val totalPracticeSeconds: Int
)
