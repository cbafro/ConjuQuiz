package com.example.conjuquiz.verb

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.conjuquiz.verbs.VerbDetailScreen
import com.example.conjuquiz.verbs.VerbsVM

@Composable
fun VerbRoute(
    viewModel: VerbVM = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    VerbDetailScreen(
        uiState = uiState,
        onRetry = { }
    )
}