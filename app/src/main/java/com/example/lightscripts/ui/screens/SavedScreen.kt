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
fun SavedScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SavedViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Column(modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick = onBack) { Text("← Back") }
        Text("Saved Verses", style = MaterialTheme.typography.headlineMedium)
        state.message?.let { Text(it) }
        if (state.saved.isEmpty()) Text("Nothing saved yet.")

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.saved, key = { it.id }) { verse ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            "${verse.reference} (${verse.translation.uppercase()})",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(verse.text)
                        TextButton(onClick = { viewModel.deleteSaved(verse.id) }) { Text("Delete") }
                    }
                }
            }
        }
    }
}