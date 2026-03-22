package com.shikko.detector.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.shikko.detector.data.AppStats
import com.shikko.detector.data.ShikkoRepository
import com.shikko.detector.data.ShikkoSession
import kotlinx.coroutines.launch

class HistoryViewModel(private val repo: ShikkoRepository) : ViewModel() {

    val sessions: LiveData<List<ShikkoSession>> = repo.getAllSessions().asLiveData()

    private val _stats = MutableLiveData<AppStats>()
    val stats: LiveData<AppStats> = _stats

    init { loadStats() }

    fun loadStats() = viewModelScope.launch {
        _stats.postValue(repo.getStats())
    }

    fun deleteSession(id: Long) = viewModelScope.launch {
        repo.deleteSession(id)
        loadStats()
    }
}
