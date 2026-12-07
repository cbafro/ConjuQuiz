package com.example.conjuquiz.data

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.conjuquiz.daos.ConjugationDAO
import com.example.conjuquiz.daos.LevelProgressDAO
import com.example.conjuquiz.daos.QuizResultDAO
import com.example.conjuquiz.daos.SavedAnswerDAO
import com.example.conjuquiz.entities.CachedConjugation
import com.example.conjuquiz.entities.Mistake
import com.example.conjuquiz.entities.QuizResult
import com.example.conjuquiz.entities.SavedAnswerEntity
import com.example.conjuquiz.entities.LevelProgressEntity

@Database(
    entities = [
        QuizResult::class,
        Mistake::class,
        CachedConjugation::class,
        SavedAnswerEntity::class,
        LevelProgressEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class ConjuDB : RoomDatabase() {
    abstract fun quizResultDao(): QuizResultDAO
    abstract fun conjugationDao(): ConjugationDAO
    abstract fun savedAnswerDao(): SavedAnswerDAO
    abstract fun levelProgressDao(): LevelProgressDAO
}