package com.biblelib.feature.bibles.view.screens

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import com.biblelib.feature.bibles.view.components.BibleRowActions
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.biblelib.core.database.entities.BibleEntity
import com.biblelib.core.ui.components.general.SectionHeaderRow
import com.biblelib.feature.bibles.view.components.MultiBibleToggleCard
import com.biblelib.feature.bibles.view.components.OtherBiblesCard
import com.biblelib.feature.bibles.view.components.PrimaryBibleCard
import com.biblelib.feature.bibles.view.components.SecondaryBiblesCard
import com.biblelib.feature.bibles.viewmodel.BiblesUiState

@Composable
fun BiblesContent(
    state: BiblesUiState,
    onOpenPrimaryPicker: () -> Unit,
    onSetMultiBibleEnabled: (Boolean) -> Unit,
    onMoveSecondary: (String, Int) -> Unit,
    onRemoveSecondary: (String) -> Unit,
    onAddToSecondary: (String) -> Unit,
    onRequestDelete: (BibleEntity) -> Unit,
    onOpenBible: (String) -> Unit,
    onResumeDownload: (String) -> Unit,
    onRestartDownload: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val primary = state.bibles.find { it.abbreviation == state.primaryAbbr }

    val otherBibles = if (state.multiBibleEnabled) {
        state.bibles.filter { it.abbreviation != state.primaryAbbr && it.abbreviation !in state.secondaryBibles }
    } else {
        state.bibles.filter { it.abbreviation != state.primaryAbbr }
    }

    val actions = BibleRowActions(
        open = onOpenBible,
        resume = onResumeDownload,
        restart = onRestartDownload,
        hasWarning = { bible ->
            when {
                bible.downloadFailed -> true
                bible.isDownloaded -> state.health[bible.abbreviation]?.isComplete == false
                else -> !state.isOnline
            }
        },
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Primary Bible", style = MaterialTheme.typography.labelMedium)
                TextButton(onClick = onOpenPrimaryPicker) { Text("Change") }
            }
        }
        item {
            PrimaryBibleCard(
                primary = primary,
                onClick = { primary?.let { onOpenBible(it.abbreviation) } },
                showWarning = primary != null && actions.hasWarning(primary),
            )
        }

        item { Spacer(Modifier.height(1.dp)) }
        item {
            MultiBibleToggleCard(
                enabled = state.multiBibleEnabled,
                onCheckedChange = onSetMultiBibleEnabled,
            )
        }

        item { Spacer(Modifier.height(1.dp)) }
        if (state.multiBibleEnabled) {
            item {
                SecondaryBiblesCard(
                    secondaryBibles = state.secondaryBibles,
                    bibles = state.bibles,
                    downloadProgress = state.downloadProgress,
                    onMove = onMoveSecondary,
                    onRemove = onRemoveSecondary,
                    onDelete = onRequestDelete,
                    actions = actions,
                )
            }
        }

        if (otherBibles.isNotEmpty()) {
            item { Spacer(Modifier.height(1.dp)) }
            item {
                OtherBiblesCard(
                    bibles = otherBibles,
                    downloadProgress = state.downloadProgress,
                    canAddToSecondary = state.multiBibleEnabled,
                    secondaryCount = state.secondaryBibles.size,
                    onAddToSecondary = onAddToSecondary,
                    onDelete = onRequestDelete,
                    actions = actions,
                )
            }
        }

        item { Spacer(Modifier.height(50.dp)) }
    }
}
