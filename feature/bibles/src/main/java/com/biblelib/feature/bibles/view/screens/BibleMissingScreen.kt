package com.biblelib.feature.bibles.view.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.biblelib.core.data.health.BibleHealthCalculator
import com.biblelib.core.data.health.BookHealth
import com.biblelib.core.ui.components.action.AppTopBar
import com.biblelib.feature.bibles.viewmodel.BibleDashboardViewModel
import com.biblelib.feature.bibles.viewmodel.RepairState

@Composable
fun BibleMissingScreen(
    navController: NavController,
    viewModel: BibleDashboardViewModel,
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(Unit) { viewModel.refresh() }

    val missing = state.health?.incompleteBooks.orEmpty()
    // A Bible with no books at all has nothing to list but still needs resolving.
    val needsRepair = state.summary?.isComplete == false
    val busy = state.repair is RepairState.Running ||
            state.repair is RepairState.Waiting || state.isDownloading

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Missing content",
                showGoBack = true,
                onNavIconClick = { navController.popBackStack() },
                actions = {
                    TextButton(onClick = viewModel::resolve, enabled = needsRepair && !busy) {
                        Text("Resolve")
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            val status = when (val repair = state.repair) {
                is RepairState.Running -> "Fetching missing content…"
                RepairState.Waiting -> "Waiting to fetch. Check your internet connection."
                RepairState.Failed -> "Couldn't fetch the content. Tap Resolve to try again."
                RepairState.Idle ->
                    if (state.isDownloading) "This Bible is still downloading." else null
            }
            (state.repair as? RepairState.Running)?.let {
                LinearProgressIndicator(progress = { it.progress }, modifier = Modifier.fillMaxWidth())
            }
            status?.let { Text(it, Modifier.padding(16.dp)) }

            when {
                state.isLoading -> CenterBox { CircularProgressIndicator() }
                !needsRepair -> CenterBox { Text("Nothing is missing.") }
                missing.isEmpty() -> CenterBox { Text("No books have been downloaded yet.") }
                else -> LazyColumn(Modifier.fillMaxSize()) {
                    items(missing, key = { it.id }) { book ->
                        ListItem(
                            headlineContent = { Text(book.name) },
                            supportingContent = { Text(describe(book)) },
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun CenterBox(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
}

private fun describe(book: BookHealth): String {
    if (book.hasNoChapters) return "No chapters downloaded"
    val (absent, short) = book.issues.partition { it.isAbsent }
    val lines = mutableListOf<String>()
    if (absent.isNotEmpty()) {
        val numbers = BibleHealthCalculator.formatRanges(absent.mapNotNull { it.number.toIntOrNull() })
        lines += "Not downloaded: chapter $numbers"
    }
    short.forEach {
        lines += "Chapter ${it.number}: ${it.foundVerses} of ${it.expectedVerses} verses"
    }
    return lines.joinToString("\n")
}
