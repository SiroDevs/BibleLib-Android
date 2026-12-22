package com.biblelib.navigation.graphs

import com.biblelib.feature.bibles.view.screens.BibleDashboardScreen
import com.biblelib.feature.bibles.view.screens.BibleMissingScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.biblelib.core.common.utils.Routes
import com.biblelib.core.data.repos.PrefsRepo
import com.biblelib.core.data.repos.ThemeRepo
import com.biblelib.core.ui.viewmodel.MainViewModel
import com.biblelib.core.ui.utils.AdaptiveWindowInfo
import com.biblelib.navigation.ReaderNavigationFrame
import com.biblelib.feature.bibles.view.screens.BiblesScreen
import com.biblelib.feature.bibles.viewmodel.BiblesViewModel
import com.biblelib.feature.saved.view.SavedScreen
import com.biblelib.feature.saved.viewmodel.SavedViewModel
import com.biblelib.feature.casting.view.screen.CastingScreen
import com.biblelib.feature.casting.viewmodel.CastingViewModel
import com.biblelib.feature.history.view.HistoryScreen
import com.biblelib.feature.history.viewmodel.HistoryViewModel
import com.biblelib.feature.reader.home.view.screens.ReaderScreen
import com.biblelib.feature.reader.home.viewmodel.ReaderViewModel
import com.biblelib.feature.reader.notes.view.NotesScreen
import com.biblelib.feature.reader.notes.viewmodel.NotesViewModel
import com.biblelib.feature.selection.view.screen.SelectionScreen
import com.biblelib.feature.selection.viewmodel.SelectionViewModel

// Registers reading and library destinations with the current window context.
fun NavGraphBuilder.mainGraph(
    navController: NavHostController,
    themeRepo: ThemeRepo,
    prefsRepo: PrefsRepo,
    mainViewModel: MainViewModel,
    adaptiveWindowInfo: AdaptiveWindowInfo,
    showReaderNavigationRail: Boolean,
    onExpand: (() -> Unit)?,
    isAdaptiveLayout: Boolean,
    onOpenInReader: ((String, String, String, String, String) -> Unit)?,
) {
    composable(Routes.SELECTION) {
        val viewModel: SelectionViewModel = hiltViewModel()
        SelectionScreen(
            navController = navController,
            viewModel = viewModel,
            themeRepo = themeRepo,
        )
    }

    composable(
        route = Routes.READER,
        arguments = listOf(
            navArgument("bibleName") { type = NavType.StringType; defaultValue = "" },
            navArgument("bibleAbbr") { type = NavType.StringType; defaultValue = "" },
            navArgument("bookId") { type = NavType.StringType; defaultValue = "" },
            navArgument("chapterId") { type = NavType.StringType; defaultValue = "" },
            navArgument("verseId") { type = NavType.StringType; defaultValue = "" },
            navArgument("searchQuery") { type = NavType.StringType; defaultValue = "" },
        )
    ) { backStackEntry ->
        val bibleName = backStackEntry.arguments?.getString("bibleName") ?: ""
        val bibleAbbr = backStackEntry.arguments?.getString("bibleAbbr") ?: ""
        val bookId = backStackEntry.arguments?.getString("bookId") ?: ""
        val chapterId = backStackEntry.arguments?.getString("chapterId") ?: ""
        val verseId = Routes.decode(backStackEntry.arguments?.getString("verseId") ?: "")
        val searchQuery = Routes.decode(backStackEntry.arguments?.getString("searchQuery") ?: "")
        val viewModel: ReaderViewModel = hiltViewModel()
        ReaderNavigationFrame(
            navController = navController,
            showNavigationRail = showReaderNavigationRail,
        ) {
            ReaderScreen(
                navController = navController,
                viewModel = viewModel,
                initialBible = bibleName,
                initialBibleAbbr = bibleAbbr,
                initialBookId = bookId,
                initialChapterId = chapterId,
                initialVerseId = verseId,
                initialSearchQry = searchQuery,
                themeRepo = themeRepo,
                prefsRepo = prefsRepo,
                adaptiveWindowInfo = adaptiveWindowInfo,
            )
        }
    }

    composable(
        route = Routes.NOTES,
        arguments = listOf(
            navArgument("bibleAbbr") { type = NavType.StringType; defaultValue = "" },
            navArgument("verseId") { type = NavType.StringType; defaultValue = "" },
            navArgument("bookId") { type = NavType.StringType; defaultValue = "" },
            navArgument("chapterId") { type = NavType.StringType; defaultValue = "" },
            navArgument("title") { type = NavType.StringType; defaultValue = "" },
            navArgument("verseText") { type = NavType.StringType; defaultValue = "" },
        )
    ) { backStackEntry ->
        val args = backStackEntry.arguments
        val bibleAbbr = args?.getString("bibleAbbr") ?: ""
        val verseId = Routes.decode(args?.getString("verseId") ?: "")
        val bookId = Routes.decode(args?.getString("bookId") ?: "")
        val chapterId = Routes.decode(args?.getString("chapterId") ?: "")
        val title = Routes.decode(args?.getString("title") ?: "")
        val verseText = Routes.decode(args?.getString("verseText") ?: "")
        val viewModel: NotesViewModel = hiltViewModel()
        NotesScreen(
            navController = navController,
            viewModel = viewModel,
            bibleAbbr = bibleAbbr,
            verseId = verseId,
            bookId = bookId,
            chapterId = chapterId,
            title = title,
            verseText = verseText,
        )
    }

    composable(Routes.HISTORY) {
        val viewModel: HistoryViewModel = hiltViewModel()
        HistoryScreen(
            navController = navController,
            viewModel = viewModel,
            onExpand = onExpand,
            isAdaptiveLayout = isAdaptiveLayout,
            onOpenInReader = onOpenInReader,
        )
    }

    composable(Routes.SAVED) {
        val viewModel: SavedViewModel = hiltViewModel()
        SavedScreen(
            navController = navController,
            viewModel = viewModel,
            onExpand = onExpand,
            isAdaptiveLayout = isAdaptiveLayout,
            onOpenInReader = onOpenInReader,
        )
    }

    composable(Routes.BIBLES) {
        val biblesVm: BiblesViewModel = hiltViewModel()
        BiblesScreen(
            navController = navController,
            mainViewModel = mainViewModel,
            viewModel = biblesVm,
        )
    }

    composable(
        route = Routes.BIBLE_DASHBOARD,
        arguments = listOf(navArgument("abbr") { type = NavType.StringType }),
    ) {
        BibleDashboardScreen(navController = navController, viewModel = hiltViewModel())
    }

    composable(
        route = Routes.BIBLE_MISSING,
        arguments = listOf(navArgument("abbr") { type = NavType.StringType }),
    ) {
        BibleMissingScreen(navController = navController, viewModel = hiltViewModel())
    }

    composable(Routes.CASTING) {
        val castingVm: CastingViewModel = hiltViewModel()
        CastingScreen(
            navController = navController,
            viewModel = castingVm,
        )
    }
}
