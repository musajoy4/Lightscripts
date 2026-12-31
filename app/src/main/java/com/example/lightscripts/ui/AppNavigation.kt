package com.example.lightscripts.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.lightscripts.ui.screens.HistoryScreen
import com.example.lightscripts.ui.screens.SavedScreen
import com.example.lightscripts.ui.screens.SearchScreen
import com.example.lightscripts.viewmodel.SearchViewModel

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val searchViewModel: SearchViewModel = viewModel()

    NavHost(navController = navController, startDestination = "search") {
        composable("search") {
            SearchScreen(
                onOpenSaved = { navController.navigate("saved") { launchSingleTop = true } },
                onOpenHistory = { navController.navigate("history") { launchSingleTop = true } },
                modifier = modifier,
                viewModel = searchViewModel
            )
        }
        composable("saved") {
            SavedScreen(onBack = { navController.popBackStack() }, modifier = modifier)
        }
        composable("history") {
            HistoryScreen(
                onBack = { navController.popBackStack() },
                onSearchAgain = {
                    searchViewModel.search(it)
                    navController.popBackStack()
                },
                modifier = modifier
            )
        }
    }
}