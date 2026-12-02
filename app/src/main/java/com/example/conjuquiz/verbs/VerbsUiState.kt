package com.example.conjuquiz.verb

import com.example.conjuquiz.ui.components.ScreenStatus

data class VerbsUiState(val verbs :List<String> = emptyList(),val status : ScreenStatus = ScreenStatus.Loading)

