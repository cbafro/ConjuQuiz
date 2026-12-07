package com.example.conjuquiz.data.reps

import com.example.conjuquiz.saved.SavedAnswerr
import kotlinx.coroutines.flow.Flow

interface SavedAnswersRep {
    fun observeAll(): Flow<List<SavedAnswerr>>
    suspend fun add(text: String)
    suspend fun remove(id: Long)
}