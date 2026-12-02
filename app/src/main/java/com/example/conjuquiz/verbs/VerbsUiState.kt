package com.example.conjuquiz.verbs

import com.example.conjuquiz.ui.components.ScreenStatus

data class VerbUiState(val verbs :List<String> = emptyList(),val status : ScreenStatus = ScreenStatus.Loading)

data class VerbsUiState( val verb: String = "", val personForms: List<String> = emptyList(), val status: ScreenStatus = ScreenStatus.Loading)