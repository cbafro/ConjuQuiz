package com.example.conjuquiz.fakes

import com.example.conjuquiz.daos.LevelProgressDAO
import com.example.conjuquiz.data.remote.ConjugatedForm
import com.example.conjuquiz.data.remote.Conjugation
import com.example.conjuquiz.data.remote.VerbInfo
import com.example.conjuquiz.data.reps.ConjugationRep
import com.example.conjuquiz.data.reps.LevelProgressRep
import com.example.conjuquiz.data.reps.LevelState
import com.example.conjuquiz.data.reps.ResultsRep
import com.example.conjuquiz.data.reps.SavedAnswersRep
import com.example.conjuquiz.entities.LevelProgressEntity
import com.example.conjuquiz.entities.Mistake
import com.example.conjuquiz.entities.QuizResult
import com.example.conjuquiz.entities.QuizResultWithMistakes
import com.example.conjuquiz.saved.SavedAnswerr
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

fun avoirConjugation() = Conjugation(
    verb = VerbInfo(infinitive = "avoir", translationEn = "have"),
    moods = mapOf(
        "indicatif" to mapOf(
            "présent" to listOf(
                ConjugatedForm(listOf("j'ai"), "je"),
                ConjugatedForm(listOf("tu as"), "tu"),
                ConjugatedForm(listOf("il a"), "il"),
                ConjugatedForm(listOf("nous avons"), "nous"),
                ConjugatedForm(listOf("vous avez"), "vous"),
                ConjugatedForm(listOf("ils ont"), "ils")
            )
        )
    )
)

class FakeConjugationRep(var shouldFail: Boolean = false) : ConjugationRep {
    val requested = mutableListOf<String>()

    override suspend fun getConjugation(verb: String): Conjugation {
        requested += verb
        if (shouldFail) throw IOException("offline")
        return avoirConjugation()
    }

    override suspend fun prefetch(verbs: List<String>) {}
}

class FakeResultsRep : ResultsRep {
    val saved = mutableListOf<Pair<QuizResult, List<Mistake>>>()

    override fun observeAllResults(): Flow<List<QuizResultWithMistakes>> = flowOf(emptyList())

    override fun observeResultById(id: Long): Flow<QuizResultWithMistakes?> = flowOf(null)

    override suspend fun saveResult(result: QuizResult, mistakes: List<Mistake>): Long {
        saved += result to mistakes
        return saved.size.toLong()
    }
}

class FakeSavedAnswersRep : SavedAnswersRep {
    private val items = MutableStateFlow<List<SavedAnswerr>>(emptyList())
    private var nextId = 1L
    val current: List<SavedAnswerr> get() = items.value

    override fun observeAll(): Flow<List<SavedAnswerr>> = items

    override suspend fun add(text: String) {
        items.value = items.value + SavedAnswerr(nextId++, text)
    }

    override suspend fun remove(id: Long) {
        items.value = items.value.filterNot { it.id == id }
    }
}

class FakeLevelProgressRep : LevelProgressRep {
    val recorded = mutableListOf<Pair<Int, Int>>()

    override fun observeLevels(): Flow<List<LevelState>> = flowOf(emptyList())

    override suspend fun recordResult(level: Int, percent: Int) {
        recorded += level to percent
    }
}

class FakeLevelProgressDAO : LevelProgressDAO {
    private val rows = MutableStateFlow<Map<Int, LevelProgressEntity>>(emptyMap())

    override fun observeAll(): Flow<List<LevelProgressEntity>> = rows.map { it.values.toList() }

    override suspend fun get(level: Int): LevelProgressEntity? = rows.value[level]

    override suspend fun upsert(progress: LevelProgressEntity) {
        rows.value = rows.value + (progress.level to progress)
    }
}