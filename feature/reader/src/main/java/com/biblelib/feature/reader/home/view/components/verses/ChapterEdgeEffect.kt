package com.biblelib.feature.reader.home.view.components.verses

import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import com.biblelib.feature.reader.home.utils.ChapterEdge
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun ChapterEdgeEffect(
    edge: ChapterEdge,
    enabled: Boolean,
    listState: LazyListState,
    chapterId: String?,
    onLeft: (ChapterEdge) -> Unit,
) {
    val currentOnLeft by rememberUpdatedState(onLeft)

    LaunchedEffect(listState, enabled, chapterId) {
        if (!enabled) return@LaunchedEffect
        snapshotFlow { listState.isAtEdge(edge) }
            .distinctUntilChanged()
            .collect { atEdge ->
                // Being at an edge isn't enough to prompt: a jump to a verse can land there.
                if (!atEdge) currentOnLeft(edge)
            }
    }
}

/**
 * Reports an edge only while the reader's own drag or fling is pushing into it.
 * Programmatic jumps (scrollToItem) never pass through nested scrolling.
 */
@Composable
fun rememberUserEdgeScroll(
    listState: LazyListState,
    onReached: (ChapterEdge) -> Unit,
): NestedScrollConnection {
    val currentOnReached by rememberUpdatedState(onReached)
    return remember(listState) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                val delta = consumed.y + available.y
                if (delta > 0f && !listState.canScrollBackward) currentOnReached(ChapterEdge.START)
                if (delta < 0f && !listState.canScrollForward) currentOnReached(ChapterEdge.END)
                return Offset.Zero
            }
        }
    }
}

private fun LazyListState.isAtEdge(edge: ChapterEdge): Boolean = when (edge) {
    ChapterEdge.START ->
        layoutInfo.visibleItemsInfo.firstOrNull()?.index == 0 && !canScrollBackward

    ChapterEdge.END ->
        layoutInfo.visibleItemsInfo.lastOrNull()?.index == layoutInfo.totalItemsCount - 1 && !canScrollForward
}
