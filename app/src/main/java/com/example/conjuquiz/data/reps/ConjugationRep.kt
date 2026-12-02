package com.example.conjuquiz.data.reps

import com.example.conjuquiz.data.remote.Conjugation

interface ConjugationRep {
    suspend fun getConjugation(verb: String): Conjugation
    suspend fun prefetch(verbs: List<String>)
}