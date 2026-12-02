package com.example.conjuquiz.verbs

import com.example.conjuquiz.ui.components.ScreenStatus

data class VerbsUiState(val verbs :List<String> = emptyList(),val status : ScreenStatus = ScreenStatus.Loading)

data class VerbUiState(val verb: String = "",
                       val tense : String = "Indicatif Présent", val personForms: List<String> = emptyList(), val status: ScreenStatus = ScreenStatus.Loading)