package com.biblelib.core.data.repos

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.biblelib.core.database.daos.HistoryDao
import com.biblelib.core.database.daos.SearchDao
import com.biblelib.core.database.entities.HistoryEntity
import com.biblelib.core.database.entities.SearchEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TrackingRepo @Inject constructor(
    private val historyDao: HistoryDao,
    private val searchDao: SearchDao,
    @ApplicationContext context: Context,
) {
    // History is pruned to the newest 200 rows, so lifetime totals are counted separately.
    private val readCounts = context.getSharedPreferences("read_counts", Context.MODE_PRIVATE)

    private val dayFormat = SimpleDateFormat("yyyyMMdd", Locale.US)

    suspend fun recordReading(entry: HistoryEntity) = withContext(Dispatchers.IO) {
        val dayKey = dayFormat.format(Date(entry.readAt))
        val existing = historyDao.findForDay(entry.bibleAbbr, entry.chapterId, dayKey)
        if (existing != null) {
            historyDao.update(
                existing.copy(
                    bibleName = entry.bibleName,
                    bookName = entry.bookName,
                    chapterRef = entry.chapterRef,
                    verseNumber = entry.verseNumber ?: existing.verseNumber,
                )
            )
        } else {
            val previous = getReadCount(entry.bibleAbbr)
            historyDao.insert(entry.copy(dayKey = dayKey))
            readCounts.edit { putInt(entry.bibleAbbr, previous + 1) }
            historyDao.pruneOld()
        }
    }

    suspend fun getReadingHistory(): List<HistoryEntity> =
        withContext(Dispatchers.IO) { historyDao.getRecent() }

    suspend fun clearHistory() = withContext(Dispatchers.IO) {
        historyDao.deleteAll()
        readCounts.edit { clear() }
    }

    /** Chapter reads, counted once per chapter per day. */
    suspend fun getReadCount(abbr: String): Int = withContext(Dispatchers.IO) {
        maxOf(readCounts.getInt(abbr, 0), historyDao.countForBible(abbr))
    }

    suspend fun getLastReadAt(abbr: String): Long? =
        withContext(Dispatchers.IO) { historyDao.lastReadAt(abbr) }

    suspend fun recordSearch(qry: String) = withContext(Dispatchers.IO) {
        searchDao.deleteByQuery(qry)
        searchDao.insert(SearchEntity(qry = qry))
        searchDao.pruneOld()
    }

    suspend fun getSearchHistory(): List<SearchEntity> =
        withContext(Dispatchers.IO) { searchDao.getRecent() }

    suspend fun clearSearchHistory() = withContext(Dispatchers.IO) { searchDao.deleteAll() }
}
