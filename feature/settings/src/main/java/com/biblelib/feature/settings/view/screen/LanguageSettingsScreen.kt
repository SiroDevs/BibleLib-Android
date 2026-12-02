package com.biblelib.feature.settings.view.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.biblelib.core.common.entity.AppLanguage
import com.biblelib.core.ui.components.action.AppTopBar
import com.biblelib.feature.settings.R
import com.biblelib.feature.settings.view.components.SettingsDropdownRow
import com.biblelib.feature.settings.view.components.SettingsGroupLabel
import com.biblelib.feature.settings.viewmodel.SettingsViewModel
import java.util.Locale

// Lets the user choose the language used by BibleLib.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageSettingsScreen(
    navController: NavController,
    settingsViewModel: SettingsViewModel,
    showGoBack: Boolean = true,
) {
    val selectedLanguage by settingsViewModel.appLanguage.collectAsState()
    val displayLocale = LocalConfiguration.current.locales[0]
    val languageOptions = remember(displayLocale) {
        AppLanguage.entries.map { language ->
            language to Locale.forLanguageTag(language.languageTag).getDisplayName(displayLocale)
        }
    }
    var isLanguageListExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.settings_language_title),
                showGoBack = showGoBack,
                onNavIconClick = { navController.popBackStack() },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { SettingsGroupLabel(stringResource(R.string.settings_language_group)) }
            item {
                SettingsDropdownRow(
                    icon = Icons.Default.Language,
                    title = stringResource(R.string.settings_language),
                    currentLabel = languageOptions.first { it.first == selectedLanguage }.second,
                    expanded = isLanguageListExpanded,
                    onToggle = { isLanguageListExpanded = !isLanguageListExpanded },
                    options = languageOptions,
                    selected = selectedLanguage,
                    onSelect = { language ->
                        isLanguageListExpanded = false
                        settingsViewModel.setAppLanguage(language)
                    },
                )
            }
        }
    }
}
