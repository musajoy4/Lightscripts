package com.example.lightscripts.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.lightscripts.ui.screens.PlaceholderScreen
import com.example.lightscripts.ui.screens.SearchScreen

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "search") {
        composable("search") {
            SearchScreen(
                onOpenSaved = { navController.navigate("saved") { launchSingleTop = true } },
                onOpenHistory = { navController.navigate("history") { launchSingleTop = true } },
                modifier = modifier
            )
        }
        composable("saved") {
            PlaceholderScreen("Saved Verses", { navController.popBackStack() }, modifier)
        }
        composable("history") {
            PlaceholderScreen("Search History", { navController.popBackStack() }, modifier)
        }
    }
}