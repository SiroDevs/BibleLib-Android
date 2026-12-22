package com.biblelib.core.database.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.biblelib.core.database.entities.HistoryEntity

@Dao
interface HistoryDao {
    @Query("SELECT * FROM histories ORDER BY readAt DESC LIMIT 100")
    suspend fun getRecent(): List<HistoryEntity>

    @Query("SELECT * FROM histories WHERE bibleAbbr = :abbr AND chapterId = :chapterId AND dayKey = :dayKey LIMIT 1")
    suspend fun findForDay(abbr: String, chapterId: String, dayKey: String): HistoryEntity?

    @Query("SELECT COUNT(*) FROM histories WHERE bibleAbbr = :abbr")
    suspend fun countForBible(abbr: String): Int

    @Query("SELECT MAX(readAt) FROM histories WHERE bibleAbbr = :abbr")
    suspend fun lastReadAt(abbr: String): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: HistoryEntity)

    @Update
    suspend fun update(history: HistoryEntity)

    @Query("DELETE FROM histories WHERE id NOT IN (SELECT id FROM histories ORDER BY readAt DESC LIMIT 200)")
    suspend fun pruneOld()

    @Query("DELETE FROM histories")
    suspend fun deleteAll()
}
