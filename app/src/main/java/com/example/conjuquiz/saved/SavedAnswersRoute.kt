package com.example.conjuquiz.saved

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle



@Composable
fun SavedAnswersRoute(onRemoveRequested: (questionId: Long) -> Unit, //// brings a delete confirm dialog in the app nav

    viewModel: SavedAnswersVM = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SavedAnswersScreen(
        uiState = uiState,
        onRemove = onRemoveRequested,

    )
}