package com.example.conjuquiz.verbs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.conjuquiz.ui.components.EmptyView
import com.example.conjuquiz.ui.components.ErrorView
import com.example.conjuquiz.ui.components.LoadingView
import com.example.conjuquiz.ui.components.ScreenStatus
import com.example.conjuquiz.ui.theme.ConjuQuizTheme
import com.example.conjuquiz.verb.TenseSection
import com.example.conjuquiz.verb.VerbUiState
import com.example.conjuquiz.verb.VerbsUiState

// list of all verbs in the verbs screen
private val allVerbs = listOf(
    "Faire", "Aller", "Avoir", "Être", "Devoir", "Pouvoir", "Vouloir",
    "Voir", "Savoir", "Comprendre", "Croire", "Parler", "Prendre",
    "Venir", "Tenir", "Demander", "Passer", "Rester", "Aimer",
)

@Composable
fun VerbsScreen(uiState: VerbsUiState, onVerbClick: (verb: String) -> Unit, modifier: Modifier = Modifier) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 120.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text("All verbs", style = MaterialTheme.typography.titleLarge)
        }
        items(uiState.verbs) { verb ->
            OutlinedCard(
                onClick = { onVerbClick(verb) },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(verb, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
fun VerbDetailScreen(
    uiState: VerbUiState,
    modifier: Modifier = Modifier,
    onRetry: () -> Unit = {}
) {
    when (uiState.status) {
        ScreenStatus.Loading -> LoadingView("Loading conjugations…", modifier)
        ScreenStatus.Error -> ErrorView("No internet connection. Please check your Wi-Fi and try again.", onRetry, modifier)
        ScreenStatus.Empty -> EmptyView("No conjugations for ${uiState.verb} yet.", modifier)
        ScreenStatus.Content -> LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(uiState.verb, style = MaterialTheme.typography.headlineMedium)
            }
            uiState.sections.forEach { section ->
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column {
                        Text(
                            section.name,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                        HorizontalDivider()
                    }
                }
                items(section.forms) { form ->
                    Text(form, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VerbsScreenPreview() {
    ConjuQuizTheme { VerbsScreen(uiState = VerbsUiState(allVerbs), onVerbClick = {}) }
}

@Preview(showBackground = true)
@Composable
private fun VerbDetailPreview() {
    ConjuQuizTheme {
        VerbDetailScreen(
            uiState = VerbUiState(
                verb = "Avoir",
                sections = listOf(
                    TenseSection(
                        "Présent",
                        listOf("j'ai", "nous avons", "tu as", "vous avez", "il a", "ils ont")
                    )
                ),
                status = ScreenStatus.Content
            )
        )
    }
}