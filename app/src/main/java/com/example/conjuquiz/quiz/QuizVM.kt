package com.example.conjuquiz.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.conjuquiz.data.QuizLevels
import com.example.conjuquiz.data.normalizeAnswer
import com.example.conjuquiz.data.reps.ConjugationRep
import com.example.conjuquiz.data.reps.LevelProgressRep
import com.example.conjuquiz.data.reps.ResultsRep
import com.example.conjuquiz.data.stripPronoun
import com.example.conjuquiz.entities.Mistake
import com.example.conjuquiz.entities.QuizResult
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.conjuquiz.data.reps.SavedAnswersRep

@HiltViewModel(assistedFactory = QuizVM.Factory::class)
class QuizVM @AssistedInject constructor(
    @Assisted private val level: Int,
    private val conjugationRep: ConjugationRep,
    private val resultsRep: ResultsRep,
    private val savedAnswersRep: SavedAnswersRep,
    private val levelProgressRep: LevelProgressRep

) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(level: Int): QuizVM
    }

    private val _uiState = MutableStateFlow(QuizUiState(level = level))
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = QuizUiState(level = level, isLoading = true)
            try {
                val quizLevel = QuizLevels.forLevel(level)
                val present = conjugationRep.getConjugation(quizLevel.verb)
                    .moods["indicatif"]?.get("présent").orEmpty()
                val questions = quizLevel.questions.mapNotNull { template ->
                    val forms = present.firstOrNull { it.pronoun == template.pronoun }?.forms.orEmpty()
                    if (forms.isEmpty()) {
                        null
                    } else {
                        QuizQuestion(
                            sentence = template.sentence,
                            verb = quizLevel.verb,
                            acceptedAnswers = forms
                                .flatMap { listOf(it, stripPronoun(it, template.pronoun)) }
                                .map(::normalizeAnswer),
                            correctAnswer = stripPronoun(forms.first(), template.pronoun)
                        )
                    }
                }
                _uiState.value = if (questions.isEmpty()) {
                    QuizUiState(level = level, isLoading = false, isError = true)
                } else {
                    QuizUiState(level = level, isLoading = false, questions = questions)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = QuizUiState(level = level, isLoading = false, isError = true)
            }
        }
    }

    fun onAnswerChange(text: String) {
        _uiState.update { it.copy(answer = text) }
    }

    fun submit() {
        val state = _uiState.value
        val question = state.current ?: return
        if (state.checked || state.answer.isBlank()) return
        val correct = normalizeAnswer(state.answer) in question.acceptedAnswers
        _uiState.update {
            it.copy(
                checked = true,
                isCorrect = correct,
                correctCount = if (correct) it.correctCount + 1 else it.correctCount,
                mistakes = if (correct) {
                    it.mistakes
                } else {
                    it.mistakes + Mistake(
                        resultId = 0,
                        questionText = question.sentence.replace("____", it.answer.trim()),
                        correctAnswer = question.correctAnswer
                    )
                }
            )
        }
    }

    fun next() {
        val state = _uiState.value
        if (!state.isLast) {
            _uiState.update {
                it.copy(index = it.index + 1, answer = "", checked = false, isCorrect = false, saved = false)
            }
            return
        }
        if (state.isSaving) return
        _uiState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            val resultId = resultsRep.saveResult(
                QuizResult(level = level, score = state.correctCount, totalQtns = state.questions.size),
                state.mistakes
            )
            levelProgressRep.recordResult(level, state.correctCount * 100 / state.questions.size)
            _uiState.update { it.copy(isSaving = false, finishedResultId = resultId) }
        }
    }

    fun save() {
        val state = _uiState.value
        val question = state.current ?: return
        if (state.saved) return
        viewModelScope.launch {
            savedAnswersRep.add(question.sentence.replace("____", question.correctAnswer))
        }
        _uiState.update { it.copy(saved = true) }
    }
}