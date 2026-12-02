package com.example.conjuquiz.verbs

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.conjuquiz.ui.components.ScreenStatus
import com.example.conjuquiz.verb.VerbsUiState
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
        VerbsUiState(
            verbs = listOf(
                "Faire", "Aller", "Avoir", "Être", "Devoir", "Pouvoir", "Vouloir",
                "Voir", "Savoir", "Comprendre", "Croire", "Parler", "Prendre",
                "Venir", "Tenir", "Demander", "Passer", "Rester", "Aimer"
            ),
            status = ScreenStatus.Content
        )
    )
    val uiState: StateFlow<VerbsUiState> = uuiState.asStateFlow()


}

