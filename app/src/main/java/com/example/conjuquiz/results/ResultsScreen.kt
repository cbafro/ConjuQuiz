package com.example.conjuquiz.results

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.conjuquiz.data.PASS_PERCENT
import com.example.conjuquiz.data.hasNextLevel
import com.example.conjuquiz.ui.components.EmptyView
import com.example.conjuquiz.ui.components.ErrorView
import com.example.conjuquiz.ui.components.LoadingView
import com.example.conjuquiz.ui.components.ScreenStatus
import com.example.conjuquiz.ui.theme.ConjuQuizTheme
// one wrong answer: what the user typed and what the right answer was
private data class Mistake(val yourAnswer: String, val correctAnswer: String)

private val sampleMistakes = listOf(
    Mistake("Je fait", "Je fais"),
    Mistake("Il ont", "Il a"),
)

/**
 * shows the results after a quiz: score, a summary, the mistakes, and buttons
 * to try again or go home.
 * @param resultId which result to show (not used yet, the data below is hardcoded)
 * @param onTryAgain called when the user taps "Try again"
 * @param onBackToHome called when the user taps "Back to Home"
 */
@Composable
fun ResultsScreen(
    uiState: ResultsUiState,
    onTryAgain: () -> Unit,
    onBackToHome: () -> Unit,
    onNextLevel: (level: Int) -> Unit,
    modifier: Modifier = Modifier

) {

    when (uiState.status) {
        ScreenStatus.Loading -> LoadingView("Loading results...", modifier)
        ScreenStatus.Error -> ErrorView("Error loading results", onRetry = {}, modifier)
        ScreenStatus.Empty -> EmptyView("No results found.", modifier)
        ScreenStatus.Content -> {
            val percent = if (uiState.total > 0) uiState.correct * 100 / uiState.total else 0
            val canAdvance = percent >= PASS_PERCENT && hasNextLevel(uiState.level)

            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.clearAndSetSemantics {
                        contentDescription = "Score: $percent percent"
                    }
                ) {
                    CircularProgressIndicator(
                        progress = { percent / 100f },
                        strokeWidth = 12.dp,
                        modifier = Modifier.size(160.dp)
                    )
                    Text("$percent%", style = MaterialTheme.typography.headlineLarge)
                }
                Text(
                    when {
                        percent == 100 -> "Perfect!"
                        percent >= 80 -> "Great job!"
                        percent >= 50 -> "Good effort"
                        else -> "Keep practicing"
                    },
                    style = MaterialTheme.typography.titleLarge
                )
                Text("${uiState.correct} correct", style = MaterialTheme.typography.bodyLarge)
                Text("${uiState.mistakes.size} mistakes", style = MaterialTheme.typography.bodyLarge)
                if (uiState.mistakes.isNotEmpty()) {
                    Text(
                        "Mistakes",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.fillMaxWidth()
                    )
                    uiState.mistakes.forEach { (yourAnswer, correctAnswer) ->
                        OutlinedCard(Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = "Incorrect",
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Column {
                                    Text(yourAnswer, style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        "Correct: $correctAnswer",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onTryAgain,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Try again") }

                if (canAdvance) {
                    OutlinedButton(
                        onClick = { onNextLevel(uiState.level + 1) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Next Level") }
                }

                OutlinedButton(
                    onClick = onBackToHome,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Back to Home") }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ResultsScreenPreview() {
    ConjuQuizTheme {
        ResultsScreen(
            uiState = ResultsUiState(
                level = 1,
                correct = 4,
                total = 5,
                mistakes = listOf("Nous avont faim." to "avons"),
                status = ScreenStatus.Content
            ),
            onTryAgain = {},
            onBackToHome = {},
            onNextLevel = {}
        )
    }
}