package com.example.lightscripts.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lightscripts.data.BibleRepository
import com.example.lightscripts.data.VerseResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchUiState(
    val isLoading: Boolean = false,
    val results: List<VerseResult> = emptyList(),
    val message: String? = null,
    val translation: String = "kjv"
)

class SearchViewModel : ViewModel() {
    private val repository = BibleRepository()
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState = _uiState.asStateFlow()

    fun search(input: String) {
        if (_uiState.value.isLoading) return
        if (input.isBlank()) {
            _uiState.update { it.copy(results = emptyList(), message = "Type at least one reference.") }
            return
        }
        _uiState.update { it.copy(isLoading = true, results = emptyList(), message = null) }
        viewModelScope.launch {
            val found = repository.search(input, _uiState.value.translation)
            finish(found)
        }
    }

    fun changeTranslation(translation: String) {
        val current = _uiState.value
        if (current.isLoading || current.translation == translation) return
        _uiState.update {
            it.copy(translation = translation, isLoading = true, results = emptyList())
        }
        viewModelScope.launch {
            finish(current.results.map { repository.fetch(it.reference, translation) })
        }
    }

    fun addToLineup(verse: VerseResult) {
        viewModelScope.launch {
            val translation = _uiState.value.translation
            val item = if (verse.translation == translation) verse
            else repository.fetch(verse.reference, translation)
            _uiState.update {
                it.copy(results = (it.results + item).distinctBy { v -> v.reference }, message = null)
            }
        }
    }

    // Keeps anything added from the AI while loading
    private fun finish(found: List<VerseResult>) {
        _uiState.update {
            it.copy(isLoading = false, results = (found + it.results).distinctBy { v -> v.reference })
        }
    }
}