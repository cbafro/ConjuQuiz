package com.example.conjuquiz.daos

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import com.example.conjuquiz.entities.SavedAnswerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedAnswerDAO {
    @Query("SELECT * FROM saved_answers")
    fun observeAll(): Flow<List<SavedAnswerEntity>>

    @Insert
    suspend fun insert(answer: SavedAnswerEntity)

    @Query("DELETE FROM saved_answers WHERE id = :id")
    suspend fun delete(id: Long)
}