package com.example.conjuquiz.depInj

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.example.conjuquiz.daos.ConjugationDAO
import com.example.conjuquiz.daos.LevelProgressDAO
import com.example.conjuquiz.daos.QuizResultDAO
import com.example.conjuquiz.data.ConjuDB
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import com.example.conjuquiz.daos.SavedAnswerDAO

@Module
@InstallIn(SingletonComponent::class)
object DBModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ConjuDB =
        Room.databaseBuilder<ConjuDB>(context, "boardgames.db")
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideLevelProgressDao(db: ConjuDB): LevelProgressDAO = db.levelProgressDao()
    @Provides
    fun provideSavedAnswerDao(db: ConjuDB): SavedAnswerDAO = db.savedAnswerDao()
    @Provides
    fun provideQuizResultDao(db: ConjuDB): QuizResultDAO = db.quizResultDao()

    @Provides
    fun provideConjugationDao(db: ConjuDB): ConjugationDAO = db.conjugationDao()
}