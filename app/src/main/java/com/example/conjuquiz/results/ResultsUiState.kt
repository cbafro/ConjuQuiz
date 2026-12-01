package com.example.conjuquiz.results

import com.example.conjuquiz.ui.components.ScreenStatus

data class ResultsUiState
    ( val correct: Int = 0, val total: Int = 0, val mistakes: List<Pair<String, String>> = emptyList(), // it will pair the answers like this :(YourAnswer, CorrectAnswer)
val status: ScreenStatus = ScreenStatus.Loading)
