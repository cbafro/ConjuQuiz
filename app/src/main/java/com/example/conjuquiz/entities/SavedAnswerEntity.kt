package com.example.conjuquiz.entities

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "saved_answers")
data class SavedAnswerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String
)