package com.example.conjuquiz.entities

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val level: Int,
    val unlocked: Boolean,
    val bestPercent: Int
)