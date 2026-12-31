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
import com.example.lightscripts.data.SavedVerseRepository
import com.example.lightscripts.viewmodel.SearchViewModel

@Composable
fun SearchScreen(
    onOpenSaved: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var input by rememberSaveable { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize().imePadding()) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "LightScripts",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onOpenSaved) { Text("Saved") }
                TextButton(onClick = onOpenHistory) { Text("History") }
            }

            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Verses, separated by ;") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.search(input) },
                    enabled = !state.isLoading
                ) { Text("Search") }

                Box {
                    OutlinedButton(
                        onClick = { menuOpen = true },
                        enabled = !state.isLoading
                    ) { Text(state.translation.uppercase() + " ▾") }

                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        listOf("kjv", "web", "asv", "bbe", "ylt", "darby").forEach { code ->
                            DropdownMenuItem(
                                text = { Text(code.uppercase()) },
                                onClick = {
                                    menuOpen = false
                                    viewModel.changeTranslation(code)
                                }
                            )
                        }
                    }
                }
            }

            if (state.isLoading) {
                CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            }
            state.message?.let { Text(it) }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 88.dp)
            ) {
                items(state.results) { result ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(result.reference, style = MaterialTheme.typography.titleMedium)
                            val error = result.error
                            if (error != null) {
                                Text(error, color = MaterialTheme.colorScheme.error)
                            } else {
                                VerseLines(result.verses)
                                val id = SavedVerseRepository.verseId(result.reference, result.translation)
                                val saved = id in state.savedIds
                                TextButton(onClick = { viewModel.save(result) }, enabled = !saved) {
                                    Text(if (saved) "Saved ✓" else "Save")
                                }
                            }
                        }
                    }
                }
            }
        }

        AiChatHead(
            addedReferences = state.results.map { it.reference }.toSet(),
            translation = state.translation,
            onAdd = { verse ->
                viewModel.addToLineup(verse)
                val references = input.split(";").map { it.trim() }.filter { it.isNotEmpty() }
                if (references.none { it.equals(verse.reference, ignoreCase = true) }) {
                    input = (references + verse.reference).joinToString("; ")
                }
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        )
    }
}