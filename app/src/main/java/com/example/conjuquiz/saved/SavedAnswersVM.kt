package com.example.conjuquiz.saved
import androidx.lifecycle.ViewModel
import com.example.conjuquiz.ui.components.ScreenStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class SavedAnswersVM @Inject constructor() : ViewModel() {

    // will the saved answer  entity later this will temp keep also saved answer
    private val uuiState = MutableStateFlow(SavedAnswerUiState (items = listOf(
                SavedAnswerr(1, "Je fais les devoirs"),
                SavedAnswerr(2, "Tu as mon coeur"),
            ),
            status = ScreenStatus.Content
        )
    )
    val uiState: StateFlow<SavedAnswerUiState> = uuiState.asStateFlow()

    fun removeAnswer(id: Long) {
        uuiState.update { state ->
            val newList = state.items.filterNot { it.id == id }
            state.copy(
                items = newList,
                status = if (newList.isEmpty()) ScreenStatus.Empty else ScreenStatus.Content
            )
        }
    }
}