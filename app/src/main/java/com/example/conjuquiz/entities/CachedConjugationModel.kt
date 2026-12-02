package com.example.conjuquiz.entities

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "cached_conjugations")
data class CachedConjugation(
    @PrimaryKey val verb: String,
    val json: String,
    val savedAt: Long = System.currentTimeMillis()
)