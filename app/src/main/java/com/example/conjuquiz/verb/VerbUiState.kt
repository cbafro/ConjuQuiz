package com.example.conjuquiz.verb

import com.example.conjuquiz.ui.components.ScreenStatus

data class TenseSection(val name: String, val forms: List<String>)

data class VerbUiState(
    val verb: String = "",
    val sections: List<TenseSection> = emptyList(),
    val status: ScreenStatus = ScreenStatus.Loading
)