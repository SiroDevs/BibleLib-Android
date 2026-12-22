package com.biblelib.core.data.repos

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.biblelib.core.common.entity.AppLanguage
import javax.inject.Inject
import javax.inject.Singleton

// Applies and resolves the application's interface language.
@Singleton
class AppLanguageManager @Inject constructor(
    private val prefsRepo: PrefsRepo,
) {
    val currentLanguage: AppLanguage
        get() = AppLanguage.fromLanguageTags(
            AppCompatDelegate.getApplicationLocales().toLanguageTags(),
        ) ?: AppLanguage.ENGLISH

    fun initialize() {
        if (prefsRepo.hasInitializedLanguage) return

        prefsRepo.hasInitializedLanguage = true
        if (AppCompatDelegate.getApplicationLocales().isEmpty) {
            setLanguage(
                AppLanguage.fromLanguageTags(LocaleListCompat.getDefault().toLanguageTags())
                    ?: AppLanguage.ENGLISH,
            )
        }
    }

    fun setLanguage(language: AppLanguage) {
        AppCompatDelegate.setApplicationLocales(
            LocaleListCompat.forLanguageTags(language.languageTag),
        )
    }
}
