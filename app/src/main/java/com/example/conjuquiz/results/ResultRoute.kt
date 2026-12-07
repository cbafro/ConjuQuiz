package com.example.conjuquiz.results

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ResultRoute(
    resultId: Long,
    onTryAgain: (level: Int) -> Unit,
    onBackToHome: () -> Unit,
    onNextLevel: (level: Int) -> Unit,
    viewModel: ResultsVM = hiltViewModel<ResultsVM, ResultsVM.Factory>(
        creationCallback = { factory -> factory.create(resultId) }
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ResultsScreen(
        uiState = uiState,
        onTryAgain = { onTryAgain(uiState.level) },
        onBackToHome = onBackToHome,
        onNextLevel = onNextLevel
    )
}