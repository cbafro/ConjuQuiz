package com.example.conjuquiz.verb

import com.example.conjuquiz.ui.components.ScreenStatus


data class VerbUiState(val verb: String = "",
                       val tense : String = "Indicatif Présent", val personForms: List<String> = emptyList(), val status: ScreenStatus = ScreenStatus.Loading)