package com.example.conjuquiz.saved

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.conjuquiz.ui.components.ConfirmDialog
import com.example.conjuquiz.ui.components.EmptyView
import com.example.conjuquiz.ui.components.ErrorView
import com.example.conjuquiz.ui.components.LoadingView
import com.example.conjuquiz.ui.components.ScreenStatus
import com.example.conjuquiz.ui.theme.ConjuQuizTheme

private data class SavedAnswer(val id: Long, val sentence: String)

private val sampleSaved = listOf(
    SavedAnswerr(1, "Je fais les devoirs"),
    SavedAnswerr(2, "Tu as mon cœur"),
    SavedAnswerr(3, "Il a un gâteau"),
)

/**
 * shows the list of answers the user saved during quizzes
 * displays a loading, error, empty, or list view depending on the status
 * @param onRemove called with the saved answer's id when the user taps the delete button
 * @param status which view to show (defaults to the normal list)
 * @param onRetry called when the user taps retry on the error view
 */
@Composable
fun SavedAnswersScreen(
    uiState: SavedAnswerUiState,
    onRemove: (questionId: Long) -> Unit,
    modifier: Modifier = Modifier,
//    status: ScreenStatus = ScreenStatus.Content,
    onRetry: () -> Unit = {}
) {
    when (uiState.status) {
        ScreenStatus.Loading -> LoadingView("Loading answers…", modifier)
        ScreenStatus.Error -> ErrorView("Error loading answers", onRetry, modifier)
        ScreenStatus.Empty -> EmptyView("No saved answers yet.", modifier)
        ScreenStatus.Content -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text("Saved Answers:", style = MaterialTheme.typography.titleLarge)
            }
            items(uiState.items, key = { it.id }) { saved ->
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(start = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            saved.sentence,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onRemove(saved.id) }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Remove saved answer: ${saved.sentence}"
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * confirmation dialog shown before removing a saved answer.
 * @param onRemove called when the user confirms the removal
 * @param onCancel called when the user backs out
 */
@Composable
fun RemoveSavedDialogContent(onRemove: () -> Unit, onCancel: () -> Unit) {
    ConfirmDialog(
        title = "Remove saved answer?",
        message = "It will be removed from your Saved Answers.",
        confirmLabel = "Remove",
        dismissLabel = "Cancel",
        onConfirm = onRemove,
        onDismiss = onCancel
    )
}

@Preview(showBackground = true)
@Composable
private fun SavedAnswersPreview() {
    ConjuQuizTheme { SavedAnswersScreen(
        uiState = SavedAnswerUiState(
            items = listOf(SavedAnswerr(1, "Je fais les devoirs"), SavedAnswerr(2, "Tu as mon cœur")),
            status = ScreenStatus.Content),
        onRemove = {}
    ) }
}

@Preview(showBackground = true)
@Composable
private fun SavedAnswersLoadingPreview() {
    ConjuQuizTheme {
        SavedAnswersScreen(
            uiState = SavedAnswerUiState(
                items = sampleSaved,
                status = ScreenStatus.Loading
            ), onRemove = {})
    }

}

@Preview(showBackground = true)
@Composable
private fun SavedAnswersErrorPreview() {
    ConjuQuizTheme {
        SavedAnswersScreen(
            uiState = SavedAnswerUiState(

                status = ScreenStatus.Error
            ),
            onRemove = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SavedAnswersEmptyPreview() {
    ConjuQuizTheme { SavedAnswersScreen(
        uiState = SavedAnswerUiState(
            status = ScreenStatus.Empty),
        onRemove = {}
    ) }
}