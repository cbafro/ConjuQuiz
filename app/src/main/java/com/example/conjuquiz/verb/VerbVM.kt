package com.example.conjuquiz.verb
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.conjuquiz.ui.components.ScreenStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class VerbVM @Inject constructor(
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val verbArg: String = savedStateHandle["verb"] ?: ""

    // Hardcoded  ih the meantime
    private val _uiState = MutableStateFlow(
        VerbUiState(
            verb = verbArg,
            tense = "Indicatif Présent",
            personForms = if (verbArg == "Avoir") {
                listOf("j'ai", "tu as", "il/elle a", "nous avons", "vous avez", "ils/elles ont")
            } else {
                emptyList() // if we don't have the verb hardcoded
            },
            status = ScreenStatus.Content
        )
    )
    val uiState: StateFlow<VerbUiState> = _uiState.asStateFlow()
}