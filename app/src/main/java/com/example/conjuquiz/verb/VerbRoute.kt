package com.example.conjuquiz.verb

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.conjuquiz.verbs.VerbDetailScreen

@Composable
fun VerbRoute(verb: String) {
    val viewModel = hiltViewModel<VerbVM, VerbVM.Factory>(
        creationCallback = { factory -> factory.create(verb) }
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    VerbDetailScreen(uiState = uiState, onRetry = viewModel::load)
}