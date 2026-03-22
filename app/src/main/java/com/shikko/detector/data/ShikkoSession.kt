package com.shikko.detector.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shikko_sessions")
data class ShikkoSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 0,
    val correctReps: Int = 0,
    val incorrectReps: Int = 0,
    val averageScore: Float = 0f,
    val notes: String = ""
) {
    val totalReps: Int get() = correctReps + incorrectReps
    val accuracy: Float get() = if (totalReps > 0) (correctReps.toFloat() / totalReps) * 100f else 0f
}

@Entity(tableName = "shikko_events")
data class ShikkoEvent(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sessionId: Long,
    val timestamp: Long = System.currentTimeMillis(),
    val eventType: EventType,
    val score: Float = 0f,
    val feedback: String = ""
)

enum class EventType {
    CORRECT_STEP,
    INCORRECT_STEP,
    GOOD_POSTURE,
    BAD_POSTURE,
    CORRECT_WEIGHT_DISTRIBUTION,
    INCORRECT_WEIGHT_DISTRIBUTION,
    SESSION_START,
    SESSION_END
}
