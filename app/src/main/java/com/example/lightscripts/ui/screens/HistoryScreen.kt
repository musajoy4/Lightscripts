package com.example.lightscripts.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lightscripts.viewmodel.SavedViewModel

@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onSearchAgain: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SavedViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Column(modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick = onBack) { Text("← Back") }
        Text("Search History", style = MaterialTheme.typography.headlineMedium)
        state.message?.let { Text(it) }
        if (state.history.isEmpty()) Text("No searches yet.")

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.history, key = { it.id }) { item ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(item.query, style = MaterialTheme.typography.titleMedium)
                        Row {
                            TextButton(onClick = { onSearchAgain(item.query) }) { Text("Search again") }
                            TextButton(onClick = { viewModel.deleteHistory(item.id) }) { Text("Delete") }
                        }
                    }
                }
            }
        }
    }
}