package com.example.conjuquiz.data.reps

import kotlinx.coroutines.flow.Flow

interface VerbsRep {

    fun ViewAllVerbs(): Flow<List<String>>
    suspend fun fetchConjugations(verb: String): Result<List<String>>
}