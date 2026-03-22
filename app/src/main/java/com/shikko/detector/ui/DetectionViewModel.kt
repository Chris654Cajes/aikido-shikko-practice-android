package com.shikko.detector.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shikko.detector.data.EventType
import com.shikko.detector.data.ShikkoRepository
import com.shikko.detector.ml.ShikkoAnalyzer
import kotlinx.coroutines.launch

class DetectionViewModel(private val repo: ShikkoRepository) : ViewModel() {

    private val _sessionId = MutableLiveData<Long?>()
    val sessionId: LiveData<Long?> = _sessionId

    private val _correctReps = MutableLiveData(0)
    val correctReps: LiveData<Int> = _correctReps

    private val _incorrectReps = MutableLiveData(0)
    val incorrectReps: LiveData<Int> = _incorrectReps

    private val _isSessionActive = MutableLiveData(false)
    val isSessionActive: LiveData<Boolean> = _isSessionActive

    private val _latestResult = MutableLiveData<ShikkoAnalyzer.AnalysisResult?>()
    val latestResult: LiveData<ShikkoAnalyzer.AnalysisResult?> = _latestResult

    private val _elapsedSeconds = MutableLiveData(0)
    val elapsedSeconds: LiveData<Int> = _elapsedSeconds

    private var sessionStartTime = 0L
    private val scoreHistory = mutableListOf<Float>()

    // Debounce: record a rep event at most once per 1.5s
    private var lastRepTime = 0L

    fun startSession() = viewModelScope.launch {
        val id = repo.startSession()
        _sessionId.postValue(id)
        _isSessionActive.postValue(true)
        _correctReps.postValue(0)
        _incorrectReps.postValue(0)
        sessionStartTime = System.currentTimeMillis()
        scoreHistory.clear()
        viewModelScope.launch {
            repo.logEvent(id, EventType.SESSION_START, 0f, "Session started")
        }
    }

    fun stopSession() = viewModelScope.launch {
        val id = _sessionId.value ?: return@launch
        val duration = ((System.currentTimeMillis() - sessionStartTime) / 1000).toInt()
        val avg = if (scoreHistory.isNotEmpty()) scoreHistory.average().toFloat() else 0f
        repo.endSession(id, duration, _correctReps.value ?: 0, _incorrectReps.value ?: 0, avg)
        repo.logEvent(id, EventType.SESSION_END, avg, "Session ended")
        _isSessionActive.postValue(false)
        _sessionId.postValue(null)
    }

    fun onAnalysisResult(result: ShikkoAnalyzer.AnalysisResult) {
        _latestResult.postValue(result)
        if (!(_isSessionActive.value ?: false)) return

        val now = System.currentTimeMillis()
        _elapsedSeconds.postValue(((now - sessionStartTime) / 1000).toInt())

        scoreHistory.add(result.overallScore)

        // Debounced rep counting
        if (now - lastRepTime > 1500L && result.isMovingCorrectly) {
            lastRepTime = now
            val id = _sessionId.value ?: return
            if (result.isCorrect) {
                _correctReps.postValue((_correctReps.value ?: 0) + 1)
                viewModelScope.launch {
                    repo.logEvent(id, EventType.CORRECT_STEP, result.overallScore, result.primaryFeedback)
                }
            } else {
                _incorrectReps.postValue((_incorrectReps.value ?: 0) + 1)
                viewModelScope.launch {
                    repo.logEvent(id, EventType.INCORRECT_STEP, result.overallScore, result.primaryFeedback)
                }
            }
        }
    }
}
