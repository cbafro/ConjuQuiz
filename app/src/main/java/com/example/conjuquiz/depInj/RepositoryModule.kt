package com.example.conjuquiz.depInj

import com.example.conjuquiz.data.reps.ConjugationRep
import com.example.conjuquiz.data.reps.LevelProgressRep
import com.example.conjuquiz.data.reps.ResultsRep
import com.example.conjuquiz.data.reps.RoomConjugationRep
import com.example.conjuquiz.data.reps.RoomLevelProgressRep
import com.example.conjuquiz.data.reps.RoomResultsRep
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.example.conjuquiz.data.reps.RoomSavedAnswersRep
import com.example.conjuquiz.data.reps.SavedAnswersRep

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindResultsRepository(impl: RoomResultsRep): ResultsRep

    @Binds
    @Singleton
    abstract fun bindConjugationRepository(impl: RoomConjugationRep): ConjugationRep

    @Binds
    @Singleton
    abstract fun bindLevelProgressRepository(impl: RoomLevelProgressRep): LevelProgressRep

    @Binds
    @Singleton
    abstract fun bindSavedAnswersRep(impl: RoomSavedAnswersRep): SavedAnswersRep
}