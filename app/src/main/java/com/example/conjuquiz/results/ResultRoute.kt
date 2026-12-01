package com.example.conjuquiz.results

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle


@Composable
fun ResultRoute (
//    resultId:Long,
    onTryAgain: () -> Unit,onBackToHome: () -> Unit,viewModel: ResultsVM = hiltViewModel()
    ) {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        ResultsScreen (uiState = uiState, onTryAgain = onTryAgain, onBackToHome = onBackToHome)
    }