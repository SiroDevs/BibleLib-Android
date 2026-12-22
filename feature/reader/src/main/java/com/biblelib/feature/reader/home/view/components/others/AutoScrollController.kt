package com.biblelib.feature.reader.home.view.components.others

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

private const val AUTO_SCROLL_BASE_PIXELS_PER_TICK = 2.5f
private const val AUTO_SCROLL_TICK_MS = 16L
// Speeds are held in tenths so repeated 0.1 steps never drift (e.g. 0.70000005x).
private const val AUTO_SCROLL_MIN_TENTHS = 1
private const val AUTO_SCROLL_MAX_TENTHS = 40
private const val AUTO_SCROLL_DEFAULT_TENTHS = 2

@Stable
class AutoScrollController(private val listState: LazyListState) {
    var isAutoScrolling by mutableStateOf(false)
        private set
    private var speedTenths by mutableIntStateOf(AUTO_SCROLL_DEFAULT_TENTHS)
    val speedMultiplier: Float get() = speedTenths / 10f

    /** Goes up each time auto-scrolling itself carries the reader to the end. */
    var endReachedCount by mutableIntStateOf(0)
        private set

    fun toggle() {
        isAutoScrolling = !isAutoScrolling
    }

    fun speedUp() {
        speedTenths = (speedTenths + 1).coerceAtMost(AUTO_SCROLL_MAX_TENTHS)
    }

    fun speedDown() {
        speedTenths = (speedTenths - 1).coerceAtLeast(AUTO_SCROLL_MIN_TENTHS)
    }

    internal suspend fun runWhileActive() {
        if (!isAutoScrolling) return
        var moved = false
        while (currentCoroutineContext().isActive && listState.canScrollForward) {
            listState.scrollBy(AUTO_SCROLL_BASE_PIXELS_PER_TICK * speedMultiplier)
            moved = true
            delay(AUTO_SCROLL_TICK_MS)
        }
        isAutoScrolling = false
        if (moved && !listState.canScrollForward) endReachedCount++
    }
}

@Composable
fun rememberAutoScrollController(listState: LazyListState): AutoScrollController {
    val controller = remember(listState) { AutoScrollController(listState) }
    LaunchedEffect(controller.isAutoScrolling, controller.speedMultiplier) {
        controller.runWhileActive()
    }
    return controller
}