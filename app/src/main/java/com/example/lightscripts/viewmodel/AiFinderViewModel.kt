package com.example.lightscripts.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lightscripts.data.AiRepository
import com.example.lightscripts.data.BibleRepository
import com.example.lightscripts.data.VerseResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AiUiState(
    val isLoading: Boolean = false,
    val suggestions: List<VerseResult> = emptyList(),
    val message: String? = null
)

class AiFinderViewModel : ViewModel() {
    private val aiRepository = AiRepository()
    private val bibleRepository = BibleRepository()
    private val _uiState = MutableStateFlow(AiUiState())
    val uiState = _uiState.asStateFlow()

    fun find(quote: String, translation: String) {
        if (_uiState.value.isLoading) return
        if (quote.isBlank()) {
            _uiState.value = AiUiState(message = "Type what you remember.")
            return
        }
        _uiState.value = AiUiState(isLoading = true)
        viewModelScope.launch {
            _uiState.value = try {
                val references = aiRepository.findReferences(quote)
                if (references.isEmpty()) {
                    AiUiState(message = "No match found. Try different words.")
                } else {
                    val verses = bibleRepository.search(references.joinToString(";"), translation)
                    AiUiState(suggestions = verses, message = "Suggestions may not be exact.")
                }
            } catch (e: Exception) {
                Log.e("LightScripts", "AI search failed", e)
                AiUiState(message = "AI search failed. Check your connection and setup.")
            }
        }
    }
}