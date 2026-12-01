package com.example.conjuquiz.saved

import com.example.conjuquiz.ui.components.ScreenStatus


// this will in the meantime hold both saved answer and saved answers

data class SavedAnswerr(val id: Long, val sentence: String)
data class SavedAnswerUiState (val items: List<SavedAnswerr> = emptyList(), val status: ScreenStatus = ScreenStatus.Loading
)