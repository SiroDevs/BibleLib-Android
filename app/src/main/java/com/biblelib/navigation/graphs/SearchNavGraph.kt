package com.biblelib.navigation.graphs

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.biblelib.core.common.utils.Routes
import com.biblelib.feature.scriptures.detail.view.ScriptureScreen
import com.biblelib.feature.scriptures.lists.view.ScripturesScreen
import com.biblelib.feature.scriptures.detail.viewmodel.ScriptureViewModel
import com.biblelib.feature.scriptures.lists.viewmodel.ScripturessViewModel
import com.biblelib.feature.scriptures.opener.view.screens.ScriptureOpenerScreen
import com.biblelib.feature.scriptures.opener.viewmodel.ScriptureOpenerViewModel
import com.biblelib.feature.search.view.screen.SearchScreen
import com.biblelib.feature.search.viewmodel.SearchViewModel

// Registers Search and its related scripture destinations.
fun NavGraphBuilder.searchGraph(
    navController: NavHostController,
    onExpand: (() -> Unit)?,
    isAdaptiveLayout: Boolean,
    onOpenInReader: ((String, String, String, String, String) -> Unit)?,
) {
    composable(Routes.SEARCH) {
        val viewModel: SearchViewModel = hiltViewModel()
        SearchScreen(
            navController = navController,
            viewModel = viewModel,
            onExpand = onExpand,
            isAdaptiveLayout = isAdaptiveLayout,
            onOpenInReader = onOpenInReader,
        )
    }

    composable(
        route = Routes.scriptures,
        arguments = listOf(
            navArgument("bibleAbbr") { type = NavType.StringType; defaultValue = "" },
            navArgument("bibleName") { type = NavType.StringType; defaultValue = "" },
        ),
    ) { backStackEntry ->
        val bibleAbbr = backStackEntry.arguments?.getString("bibleAbbr") ?: ""
        val bibleName = Routes.decode(backStackEntry.arguments?.getString("bibleName") ?: "")
        val viewModel: ScriptureOpenerViewModel = hiltViewModel()
        ScriptureOpenerScreen(
            navController = navController,
            viewModel = viewModel,
            bibleAbbr = bibleAbbr,
            bibleName = bibleName,
            onExpand = onExpand,
        )
    }

    composable(Routes.SCRIPTURES) {
        val viewModel: ScripturessViewModel = hiltViewModel()
        ScripturesScreen(
            navController = navController,
            viewModel = viewModel,
            onExpand = onExpand,
        )
    }

    composable(
        route = Routes.SCRIPTURE_DETAIL,
        arguments = listOf(
            navArgument("listId") { type = NavType.LongType },
        ),
    ) { backStackEntry ->
        val listId = backStackEntry.arguments?.getLong("listId") ?: 0L
        val viewModel: ScriptureViewModel = hiltViewModel()
        ScriptureScreen(
            navController = navController,
            viewModel = viewModel,
            listId = listId,
            onExpand = onExpand,
        )
    }
}
