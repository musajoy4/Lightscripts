package com.example.lightscripts.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lightscripts.data.BibleRepository
import com.example.lightscripts.data.VerseResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SearchUiState(
    val isLoading: Boolean = false,
    val results: List<VerseResult> = emptyList(),
    val message: String? = null
)

class SearchViewModel : ViewModel() {
    private val repository = BibleRepository()
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState = _uiState.asStateFlow()

    fun search(input: String) {
        if (_uiState.value.isLoading) return
        if (input.isBlank()) {
            _uiState.value = SearchUiState(message = "Type at least one reference.")
            return
        }
        _uiState.value = SearchUiState(isLoading = true)
        viewModelScope.launch {
            val results = repository.search(input)
            _uiState.value = SearchUiState(results = results)
        }
    }
}