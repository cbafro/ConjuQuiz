package com.example.conjuquiz.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.conjuquiz.data.reps.SavedAnswersRep
import com.example.conjuquiz.ui.components.ScreenStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SavedAnswersVM @Inject constructor(
    private val rep: SavedAnswersRep
) : ViewModel() {

    // reads the saved answers from the database and turns them into screen state
    val uiState: StateFlow<SavedAnswerUiState> = rep.observeAll()
        .map { items ->
            SavedAnswerUiState(
                items = items,
                status = if (items.isEmpty()) ScreenStatus.Empty else ScreenStatus.Content
            )
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            SavedAnswerUiState(items = emptyList(), status = ScreenStatus.Empty)
        )

    // deletes from the database; the list updates by itself
    fun removeAnswer(id: Long) {
        viewModelScope.launch { rep.remove(id) }
    }
}