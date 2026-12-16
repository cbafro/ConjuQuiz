package com.example.conjuquiz.verb

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.conjuquiz.data.reps.ConjugationRep
import com.example.conjuquiz.ui.components.ScreenStatus
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = VerbVM.Factory::class)
class VerbVM @AssistedInject constructor(
    @Assisted private val verbArg: String,
    private val conjugationRep: ConjugationRep,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(verb: String): VerbVM
    }

    // API key to the name shown on screen
    private val tenses = listOf(
        "présent" to "Présent",
        "passé-composé" to "Passé composé",
        "imparfait" to "Imparfait",
        "futur-simple" to "Futur simple"
    )

    // order that fills the grid left to right: singular on the left, plural on the right
    private val pronounOrder = listOf("je", "nous", "tu", "vous", "il", "ils")

    private val _uiState = MutableStateFlow(VerbUiState(verb = verbArg))
    val uiState: StateFlow<VerbUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(status = ScreenStatus.Loading) }

            // Check for internet connection
            if (!networkMonitor.isOnline()) {
                _uiState.update { it.copy(status = ScreenStatus.Error) }
                return@launch
            }

            try {
                val indicatif = conjugationRep.getConjugation(verbArg).moods["indicatif"].orEmpty()
                val sections = tenses.mapNotNull { (key, label) ->
                    val byPronoun = indicatif[key].orEmpty().associateBy { it.pronoun }
                    val forms = pronounOrder.mapNotNull { byPronoun[it]?.forms?.firstOrNull() }
                    if (forms.isEmpty()) null else TenseSection(label, forms)
                }
                _uiState.update {
                    it.copy(
                        sections = sections,
                        status = if (sections.isEmpty()) ScreenStatus.Empty else ScreenStatus.Content
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(status = ScreenStatus.Error) }
            }
        }
    }
}