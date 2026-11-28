package com.biblelib.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.weight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

// Keeps primary navigation within the reader workspace.
@Composable
fun ReaderNavigationFrame(
    navController: NavController,
    showNavigationRail: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val backStackEntry by navController.currentBackStackEntryAsState()

    Row(modifier.fillMaxSize()) {
        if (showNavigationRail) {
            PrimaryNavigationRail(
                navController = navController,
                currentDestination = backStackEntry?.destination,
            )
        }
        Box(Modifier.weight(1f)) { content() }
    }
}
