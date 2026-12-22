package com.biblelib.feature.bibles.view.screens

import android.text.format.DateUtils
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.biblelib.core.common.utils.Routes
import com.biblelib.core.data.health.BookHealth
import com.biblelib.core.data.health.Testament
import com.biblelib.core.ui.components.action.AppTopBar
import com.biblelib.feature.bibles.viewmodel.BibleDashboardState
import com.biblelib.feature.bibles.viewmodel.BibleDashboardViewModel
import com.biblelib.feature.bibles.viewmodel.BibleStats

@Composable
internal fun healthyColor(): Color =
    if (isSystemInDarkTheme()) Color(0xFF81C784) else Color(0xFF2E7D32)

@Composable
fun BibleDashboardScreen(
    navController: NavController,
    viewModel: BibleDashboardViewModel,
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(Unit) { viewModel.refresh() }

    Scaffold(
        topBar = {
            AppTopBar(
                title = state.bible?.name ?: "Bible",
                showGoBack = true,
                onNavIconClick = { navController.popBackStack() },
            )
        },
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                HealthCard(state) {
                    state.bible?.let {
                        navController.navigate(Routes.bibleMissing(it.abbreviation))
                    }
                }
            }
            item { StatsGrid(state.stats) }

            val books = state.health?.books.orEmpty()
            listOf(
                Testament.OLD to "Old Testament",
                Testament.NEW to "New Testament",
                Testament.OTHER to "Other books",
            ).forEach { (testament, title) ->
                val section = books.filter { it.testament == testament }
                if (section.isNotEmpty()) {
                    item {
                        Text(
                            "$title: ${section.count { it.isComplete }} of ${section.size} books complete",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(top = 12.dp),
                        )
                    }
                    items(section, key = { it.id }) { BookRow(it) }
                }
            }
        }
    }
}

@Composable
private fun HealthCard(state: BibleDashboardState, onShowMissing: () -> Unit) {
    val summary = state.summary
    val healthy = summary?.isComplete == true
    val color = if (healthy) healthyColor() else MaterialTheme.colorScheme.error
    val percent = summary?.percent ?: 0

    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { percent / 100f },
                    modifier = Modifier.size(120.dp),
                    color = color,
                    trackColor = color.copy(alpha = 0.2f),
                    strokeWidth = 10.dp,
                )
                Text(
                    "$percent%",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = color,
                )
            }
            Text(
                when {
                    healthy -> "All books and verses are on this device"
                    state.isDownloading -> "Download not finished yet"
                    else -> "Some content is missing"
                },
                style = MaterialTheme.typography.titleMedium,
            )
            if (!healthy) Button(onClick = onShowMissing) { Text("See what's missing") }
        }
    }
}

@Composable
private fun StatsGrid(stats: BibleStats) {
    val tiles = listOf(
        "Chapter reads" to stats.reads,
        "Bookmarks" to stats.bookmarks,
        "Highlights" to stats.highlights,
        "Notes" to stats.notes,
        "Saved scriptures" to stats.scriptures,
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        tiles.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (label, value) -> StatTile(label, "$value", Modifier.weight(1f)) }
                if (row.size == 1) {
                    val lastRead = stats.lastReadAt
                        ?.let { DateUtils.getRelativeTimeSpanString(it).toString() }
                        ?: "Never"
                    StatTile("Last read", lastRead, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier) {
    Card(modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun BookRow(book: BookHealth) {
    Column {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(book.name, Modifier.weight(1f))
            Text(
                if (book.hasNoChapters) "No chapters"
                else "${book.completeChapters} / ${book.totalChapters}",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(end = 8.dp),
            )
            Icon(
                if (book.isComplete) Icons.Default.CheckCircle else Icons.Default.Warning,
                contentDescription = if (book.isComplete) "Complete" else "Incomplete",
                tint = if (book.isComplete) healthyColor() else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp),
            )
        }
        HorizontalDivider()
    }
}
