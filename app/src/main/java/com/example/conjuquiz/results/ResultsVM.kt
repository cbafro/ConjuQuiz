package com.example.conjuquiz.results

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.conjuquiz.data.reps.ResultsRep
import com.example.conjuquiz.ui.components.ScreenStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject


@HiltViewModel
class ResultsVM @Inject constructor(
    repository: ResultsRep,
    savedStateHandle: SavedStateHandle //hands the arg before the ui is redrew
) : ViewModel() {


    private val resultId: Long = savedStateHandle["resultId"] ?: 0L // 0l-> no results/null

    val uiState: StateFlow<ResultsUiState> = repository.observeResultById(resultId)
        .map { resultWithMistakes ->


            if (resultWithMistakes == null) {

                ResultsUiState(status = ScreenStatus.Empty)
            } else {


                ResultsUiState(
                    correct = resultWithMistakes.result.score,
                    total = resultWithMistakes.result.totalQtns,
                    // puts the  Mistakes to a  pair
                    mistakes = resultWithMistakes.mistakes.map {
                        it.questionText to it.correctAnswer
                    },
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



