package com.example.conjuquiz.data

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.conjuquiz.daos.ConjugationDAO
import com.example.conjuquiz.daos.QuizResultDAO
import com.example.conjuquiz.entities.CachedConjugation
import com.example.conjuquiz.entities.Mistake
import com.example.conjuquiz.entities.QuizResult

@Database(
    entities = [QuizResult::class, Mistake::class, CachedConjugation::class],
    version = 2,
    exportSchema = true
)
abstract class ConjuDB : RoomDatabase() {
    abstract fun quizResultDao(): QuizResultDAO
    abstract fun conjugationDao(): ConjugationDAO
}