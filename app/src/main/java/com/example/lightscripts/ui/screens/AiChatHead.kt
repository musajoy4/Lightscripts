package com.example.lightscripts.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lightscripts.data.VerseResult
import com.example.lightscripts.viewmodel.AiFinderViewModel

@Composable
fun AiChatHead(
    addedReferences: Set<String>,
    translation: String,
    onAdd: (VerseResult) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AiFinderViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var isOpen by rememberSaveable { mutableStateOf(false) }
    var quote by rememberSaveable { mutableStateOf("") }

    Column(modifier = modifier, horizontalAlignment = Alignment.End) {
        if (isOpen) {
            Card(
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text("AI Verse Finder (test mode)", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = quote,
                        onValueChange = { quote = it },
                        label = { Text("What do you remember?") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { viewModel.find(quote, translation) },
                        enabled = !state.isLoading
                    ) { Text("Find") }

                    if (state.isLoading) CircularProgressIndicator()
                    state.message?.let { Text(it) }

                    LazyColumn(Modifier.heightIn(max = 300.dp)) {
                        items(state.suggestions) { verse ->
                            Column(Modifier.padding(vertical = 6.dp)) {
                                Text(verse.reference, style = MaterialTheme.typography.titleSmall)
                                val error = verse.error
                                if (error != null) {
                                    Text(error, color = MaterialTheme.colorScheme.error)
                                } else {
                                    VerseLines(verse.verses)
                                    val added = verse.reference in addedReferences
                                    TextButton(onClick = { onAdd(verse) }, enabled = !added) {
                                        Text(if (added) "Added" else "Add to lineup")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        FloatingActionButton(onClick = { isOpen = !isOpen }) {
            Text(if (isOpen) "✕" else "AI")
        }
    }
}