package com.example.lightscripts.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lightscripts.data.BibleRepository
import com.example.lightscripts.data.SavedVerseRepository
import com.example.lightscripts.data.VerseResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchUiState(
    val isLoading: Boolean = false,
    val results: List<VerseResult> = emptyList(),
    val message: String? = null,
    val translation: String = "kjv",
    val savedIds: Set<String> = emptySet()
)

class SearchViewModel : ViewModel() {
    private val repository = BibleRepository()
    private val savedRepository = SavedVerseRepository()
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            savedRepository.savedVerses()
                .catch { Log.e("LightScripts", "Firebase error", it) }
                .collect { list ->
                    _uiState.update { it.copy(savedIds = list.map { v -> v.id }.toSet()) }
                }
        }
    }

    fun search(input: String) {
        if (_uiState.value.isLoading) return
        if (input.isBlank()) {
            _uiState.update { it.copy(results = emptyList(), message = "Type at least one reference.") }
            return
        }
        _uiState.update { it.copy(isLoading = true, results = emptyList(), message = null) }
        viewModelScope.launch {
            val translation = _uiState.value.translation
            val found = repository.search(input, translation)
            finish(found)
            if (found.any { it.error == null }) addHistory(input.trim(), translation)
        }
    }

    fun save(verse: VerseResult) {
        viewModelScope.launch {
            try {
                savedRepository.save(verse)
            } catch (e: Exception) {
                Log.e("LightScripts", "Save failed", e)
                _uiState.update { it.copy(message = "Could not save. Check your Firebase setup.") }
            }
        }
    }

    private fun addHistory(query: String, translation: String) {
        viewModelScope.launch {
            try {
                savedRepository.addHistory(query, translation)
            } catch (e: Exception) {
                Log.e("LightScripts", "History failed", e)
            }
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

    private fun finish(found: List<VerseResult>) {
        _uiState.update {
            it.copy(isLoading = false, results = (found + it.results).distinctBy { v -> v.reference })
        }
    }
}