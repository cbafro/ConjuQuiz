package com.example.conjuquiz.results

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.conjuquiz.data.reps.ResultsRep
import com.example.conjuquiz.ui.components.ScreenStatus
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel(assistedFactory = ResultsVM.Factory::class)
class ResultsVM @AssistedInject constructor(
    @Assisted resultId: Long,
    repository: ResultsRep
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(resultId: Long): ResultsVM
    }

    val uiState: StateFlow<ResultsUiState> = repository.observeResultById(resultId)
        .map { resultWithMistakes ->
            if (resultWithMistakes == null) {
                ResultsUiState(status = ScreenStatus.Empty)
            } else {
                ResultsUiState(
                    level = resultWithMistakes.result.level,
                    correct = resultWithMistakes.result.score,
                    total = resultWithMistakes.result.totalQtns,
                    mistakes = resultWithMistakes.mistakes.map { it.questionText to it.correctAnswer },
                    status = ScreenStatus.Content
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ResultsUiState()
        )
}