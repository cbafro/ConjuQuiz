package com.example.conjuquiz.daos

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.conjuquiz.entities.LevelProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LevelProgressDAO {
    @Query("SELECT * FROM level_progress")
    fun observeAll(): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE level = :level")
    suspend fun get(level: Int): LevelProgressEntity?

    @Upsert
    suspend fun upsert(progress: LevelProgressEntity)
}