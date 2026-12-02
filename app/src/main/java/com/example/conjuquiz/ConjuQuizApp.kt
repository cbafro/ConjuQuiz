package com.example.conjuquiz

import android.app.Application
import com.example.conjuquiz.data.QuizLevels
import com.example.conjuquiz.data.reps.ConjugationRep
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@HiltAndroidApp
class ConjuQuizApp : Application() {

    @Inject lateinit var conjugationRep: ConjugationRep

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch { conjugationRep.prefetch(QuizLevels.all.map { it.verb }) }
    }
}