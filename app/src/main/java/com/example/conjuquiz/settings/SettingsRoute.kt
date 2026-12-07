package com.example.conjuquiz.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SettingsRoute(
    theme: String,
    onThemeChange: (String) -> Unit,
    viewModel: SettingsVM = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsScreen(
        uiState = uiState.copy(theme = theme),
        onThemeSelected = onThemeChange,
        onRemindersToggled = viewModel::onRemindersToggled
    )
}
