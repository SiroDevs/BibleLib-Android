package com.biblelib.core.database.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.biblelib.core.database.entities.ScripturesEntity

@Dao
interface ScripturesDao {
    @Insert
    suspend fun insert(list: ScripturesEntity): Long

    @Query("SELECT * FROM SCRIPTURES ORDER BY createdAt DESC")
    suspend fun getAll(): List<ScripturesEntity>

    @Query("SELECT * FROM SCRIPTURES WHERE id = :listId LIMIT 1")
    suspend fun getById(listId: Long): ScripturesEntity?

    @Query("UPDATE SCRIPTURES SET name = :name WHERE id = :listId")
    suspend fun rename(listId: Long, name: String)

    @Query("DELETE FROM SCRIPTURES WHERE id = :listId")
    suspend fun delete(listId: Long)

    @Query("DELETE FROM SCRIPTURES")
    suspend fun deleteAll()
}
