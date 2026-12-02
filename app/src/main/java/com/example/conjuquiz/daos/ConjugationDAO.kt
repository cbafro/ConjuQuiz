package com.example.conjuquiz.daos

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.conjuquiz.entities.CachedConjugation

@Dao
interface ConjugationDAO {

    @Query("SELECT * FROM cached_conjugations WHERE verb = :verb")
    suspend fun getConjugation(verb: String): CachedConjugation?

    @Upsert
    suspend fun upsertConjugation(conjugation: CachedConjugation)
}