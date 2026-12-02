package com.example.conjuquiz.verbs

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.conjuquiz.ui.components.ScreenStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject


@HiltViewModel
class VerbsVM @Inject constructor(
    // private val repository: VerbRepository,
    savedStateHandle : SavedStateHandle) : ViewModel() {

    //
    private val verb: String = savedStateHandle["verb"] ?: ""

    private val uuiState = MutableStateFlow(
        VerbUiState(
            verb = verb,
            tense = "Indicatif Présent",
            personForms = if (verb == "Avoir")
                listOf(
                "j'ai",
                "tu as",
                "il/elle a"
            ) else emptyList(),
            status = ScreenStatus.Content
        )
    )
    val uiState: StateFlow<VerbUiState> = uuiState.asStateFlow()


}

