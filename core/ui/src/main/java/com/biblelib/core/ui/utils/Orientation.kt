package com.biblelib.core.ui.utils

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowDpSize
import androidx.compose.runtime.Composable

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun isLandscape(): Boolean {
    val windowSizeDp = currentWindowDpSize()
    return windowSizeDp.width > windowSizeDp.height
}