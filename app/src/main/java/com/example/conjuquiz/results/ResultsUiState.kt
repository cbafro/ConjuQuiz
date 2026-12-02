package com.example.conjuquiz.results

import com.example.conjuquiz.ui.components.ScreenStatus

data class ResultsUiState(
    val level: Int = 1,
    val correct: Int = 0,
    val total: Int = 0,
    val mistakes: List<Pair<String, String>> = emptyList(),
    val status: ScreenStatus = ScreenStatus.Loading
)