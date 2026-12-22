package com.biblelib.core.common.entity

import java.util.Locale

// Defines the languages BibleLib can use for its interface.
enum class AppLanguage(val languageTag: String) {
    ENGLISH("en"),
    SPANISH("es"),
    SIMPLIFIED_CHINESE("zh-Hans"),
    ARABIC("ar"),
    PORTUGUESE("pt"),
    FRENCH("fr"),
    GERMAN("de"),
    JAPANESE("ja"),
    KOREAN("ko"),
    HINDI("hi"),
    INDONESIAN("id"),
    RUSSIAN("ru"),
    ITALIAN("it"),
    TURKISH("tr"),
    VIETNAMESE("vi"),
    ;

    fun matches(locale: Locale): Boolean = when (this) {
        SIMPLIFIED_CHINESE -> {
            locale.language == "zh" &&
                (locale.script.equals("Hans", ignoreCase = true) || locale.country in simplifiedChineseRegions)
        }
        else -> locale.language == languageTag
    }

    companion object {
        private val simplifiedChineseRegions = setOf("CN", "SG")

        fun fromLocale(locale: Locale?): AppLanguage? = locale?.let { selectedLocale ->
            entries.firstOrNull { it.matches(selectedLocale) }
        }

        fun fromLanguageTags(languageTags: String): AppLanguage? =
            languageTags.split(',')
                .asSequence()
                .map(Locale::forLanguageTag)
                .mapNotNull(::fromLocale)
                .firstOrNull()
    }
}
