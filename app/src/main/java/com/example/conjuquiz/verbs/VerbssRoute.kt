package com.example.conjuquiz.verbs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun VerbssRoute(
    onVerbClick: (String) -> Unit,
    viewModel: VerbsVM = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    VerbsScreen(
        uiState = uiState,
        onVerbClick = onVerbClick
    )
}