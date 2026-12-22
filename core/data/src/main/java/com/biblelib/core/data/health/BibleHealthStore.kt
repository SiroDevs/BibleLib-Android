package com.biblelib.core.data.health

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Remembers the last check result per Bible, so lists can show warnings without re-scanning. */
@Singleton
class BibleHealthStore @Inject constructor(@ApplicationContext context: Context) {
    private val prefs = context.getSharedPreferences("bible_health", Context.MODE_PRIVATE)

    private val _summaries = MutableStateFlow(load())
    val summaries: StateFlow<Map<String, BibleHealthSummary>> = _summaries.asStateFlow()

    fun save(abbr: String, summary: BibleHealthSummary) {
        prefs.edit {
            putString(SUMMARY + abbr, "${summary.done},${summary.total},${summary.checkedAt}")
        }
        _summaries.update { it + (abbr to summary) }
    }

    fun confirmedChapters(abbr: String): Set<String> =
        prefs.getStringSet(CONFIRMED + abbr, emptySet()).orEmpty().toSet()

    fun addConfirmed(abbr: String, chapterIds: Set<String>) {
        if (chapterIds.isEmpty()) return
        prefs.edit { putStringSet(CONFIRMED + abbr, confirmedChapters(abbr) + chapterIds) }
    }

    fun clear(abbr: String) {
        prefs.edit {
            remove(SUMMARY + abbr)
            remove(CONFIRMED + abbr)
        }
        _summaries.update { it - abbr }
    }

    fun clearAll() {
        prefs.edit { clear() }
        _summaries.value = emptyMap()
    }

    private fun load(): Map<String, BibleHealthSummary> =
        prefs.all.mapNotNull { (key, value) ->
            if (!key.startsWith(SUMMARY)) return@mapNotNull null
            val parts = (value as? String)?.split(",") ?: return@mapNotNull null
            val done = parts.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
            val total = parts.getOrNull(1)?.toIntOrNull() ?: return@mapNotNull null
            val at = parts.getOrNull(2)?.toLongOrNull() ?: return@mapNotNull null
            key.removePrefix(SUMMARY) to BibleHealthSummary(done, total, at)
        }.toMap()

    private companion object {
        const val SUMMARY = "summary_"
        const val CONFIRMED = "confirmed_"
    }
}
