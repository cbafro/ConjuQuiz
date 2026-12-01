package com.example.conjuquiz.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class SettingsVM @Inject constructor() : ViewModel() {

    private val uuiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = uuiState.asStateFlow()

    fun onThemeSelected(theme: String) {
        uuiState.update { it.copy(theme = theme) }
    }

    fun onRemindersToggled(enabled: Boolean) {
        uuiState.update { it.copy(reminders = enabled) }
    }
}