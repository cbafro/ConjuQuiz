package com.example.conjuquiz.quiz

import com.example.conjuquiz.entities.Mistake

data class QuizQuestion(
    val sentence: String,
    val verb: String,
    val acceptedAnswers: List<String>,
    val correctAnswer: String
)

data class QuizUiState(
    val isLoading: Boolean = true,
    val isError: Boolean = false,
    val level: Int = 1,
    val questions: List<QuizQuestion> = emptyList(),
    val index: Int = 0,
    val answer: String = "",
    val checked: Boolean = false,
    val isCorrect: Boolean = false,
    val saved: Boolean = false,
    val correctCount: Int = 0,
    val mistakes: List<Mistake> = emptyList(),
    val isSaving: Boolean = false,
    val finishedResultId: Long? = null
) {
    val current: QuizQuestion? get() = questions.getOrNull(index)
    val isLast: Boolean get() = index == questions.lastIndex
}