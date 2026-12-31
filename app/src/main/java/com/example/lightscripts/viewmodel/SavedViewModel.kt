package com.example.lightscripts.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lightscripts.data.HistoryItem
import com.example.lightscripts.data.SavedVerse
import com.example.lightscripts.data.SavedVerseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SavedUiState(
    val saved: List<SavedVerse> = emptyList(),
    val history: List<HistoryItem> = emptyList(),
    val message: String? = null
)

class SavedViewModel : ViewModel() {
    private val repository = SavedVerseRepository()
    private val _uiState = MutableStateFlow(SavedUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.savedVerses()
                .catch { showError(it) }
                .collect { list -> _uiState.update { it.copy(saved = list) } }
        }
        viewModelScope.launch {
            repository.history()
                .catch { showError(it) }
                .collect { list -> _uiState.update { it.copy(history = list) } }
        }
    }

    fun deleteSaved(id: String) = run { repository.deleteSaved(id) }

    fun deleteHistory(id: String) = run { repository.deleteHistory(id) }

    private fun run(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (e: Exception) {
                showError(e)
            }
        }
    }

    private fun showError(e: Throwable) {
        Log.e("LightScripts", "Firebase error", e)
        _uiState.update { it.copy(message = "Could not reach your saved data.") }
    }
}