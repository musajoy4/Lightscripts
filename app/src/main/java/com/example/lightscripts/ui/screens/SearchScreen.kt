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
import com.example.lightscripts.viewmodel.SearchViewModel

@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var input by rememberSaveable { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text("LightScripts", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("Verses, separated by ;") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { viewModel.search(input) },
            enabled = !state.isLoading,
            modifier = Modifier.padding(vertical = 8.dp)
        ) { Text("Search") }

        if (state.isLoading) {
            CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
        }
        state.message?.let { Text(it) }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.results) { verse ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(verse.reference, style = MaterialTheme.typography.titleMedium)
                        Text(
                            verse.error ?: verse.text,
                            color = if (verse.error != null) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}