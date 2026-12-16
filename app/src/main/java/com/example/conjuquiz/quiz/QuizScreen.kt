package com.example.conjuquiz.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.conjuquiz.ui.components.ConfirmDialog
import com.example.conjuquiz.ui.components.ErrorView
import com.example.conjuquiz.ui.components.LoadingView
import com.example.conjuquiz.ui.theme.ConjuQuizTheme
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

@Composable
fun QuizRoute(
    level: Int,
    onFinished: (resultId: Long) -> Unit,
    viewModel: QuizVM = hiltViewModel<QuizVM, QuizVM.Factory>(
        creationCallback = { factory -> factory.create(level) }
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.finishedResultId) {
        state.finishedResultId?.let(onFinished)
    }

    // NOTIFICATION FOR UNFINISHED QUIZ

    val context = LocalContext.current

    // ask to send notifications
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    LifecycleStartEffect(Unit) {
        // user is here, so cancel the reminder
        WorkManager.getInstance(context).cancelAllWorkByTag("reminder")

        // when the user leaves
        onStopOrDispose {
            // user left before finishing, so remind them in 5 seconds
            if (viewModel.uiState.value.finishedResultId == null) {
                val request = OneTimeWorkRequestBuilder<QuizReminder>()
                    .setInitialDelay(7, TimeUnit.SECONDS)
                    .addTag("reminder")
                    .build()
                // hands reminder to android to run later
                WorkManager.getInstance(context).enqueue(request)
            }
        }
    }

    QuizScreen(
        state = state,
        onAnswerChange = viewModel::onAnswerChange,
        onSubmit = viewModel::submit,
        onNext = viewModel::next,
        onSave = viewModel::save,
        onRetry = viewModel::load
    )
}

@Composable
fun QuizScreen(
    state: QuizUiState,
    onAnswerChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onNext: () -> Unit,
    onSave: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        state.isLoading -> LoadingView("Loading question…", modifier)
        state.isError -> ErrorView("Error loading question", onRetry, modifier)
        else -> QuizContent(state, onAnswerChange, onSubmit, onNext, onSave, modifier)
    }
}

// displays the actual quiz questions and handles the users answers
@Composable
private fun QuizContent(
    state: QuizUiState,
    onAnswerChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onNext: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val question = state.current ?: return

    // arranges quiz elements vertically
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // displays difficulty level and current question number
        Text(
            "Level ${state.level} · Question ${state.index + 1} of ${state.questions.size}",
            style = MaterialTheme.typography.titleMedium
        )

        // displays the sentence and the french verb being conjugated
        Text("${question.sentence} (${question.verb})", style = MaterialTheme.typography.headlineSmall)

        // creates a text field where user can enter their answer
        OutlinedTextField(
            value = state.answer,
            onValueChange = onAnswerChange,
            label = { Text("Type answer") },
            singleLine = true,
            enabled = !state.checked,
            modifier = Modifier.fillMaxWidth()
        )
        if (!state.checked) {
            Button(
                onClick = onSubmit,
                enabled = state.answer.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Submit") }
        } else {
            FeedbackRow(correct = state.isCorrect, correctAnswer = question.correctAnswer)
            Button(
                onClick = onNext,
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (state.isLast) "See results" else "Next question") }
            if (state.isCorrect) {
                OutlinedButton(
                    onClick = onSave,
                    enabled = !state.saved,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (state.saved) "Saved" else "Save question") }
            }
        }
    }
}

// displays feedback after the user submits an answer
@Composable
private fun FeedbackRow(correct: Boolean, correctAnswer: String) {
    // chooses a color depending on whether the answer is correct
    val color = if (correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            if (correct) Icons.Filled.Check else Icons.Filled.Close,
            contentDescription = null,
            tint = color
        )
        Text(
            if (correct) "Correct!" else "Incorrect. The answer is $correctAnswer.",
            style = MaterialTheme.typography.titleMedium,
            color = color
        )
    }
}

// creates the confirmation dialog shown when the user tries to leave the quiz
@Composable
fun ExitQuizDialogContent(onLeave: () -> Unit, onStay: () -> Unit) {
    ConfirmDialog(
        title = "Leave quiz?",
        message = "Your progress on this quiz will be lost.",
        confirmLabel = "Leave",
        dismissLabel = "Stay",
        onConfirm = onLeave,
        onDismiss = onStay
    )
}

private val previewState = QuizUiState(
    isLoading = false,
    questions = listOf(QuizQuestion("Tu ____ un chat.", "avoir", listOf("as", "tu as"), "as")),
    answer = "as",
    checked = true,
    isCorrect = true
)

@Preview(showBackground = true)
@Composable
private fun QuizContentPreview() {
    ConjuQuizTheme { QuizScreen(previewState, {}, {}, {}, {}, {}) }
}

@Preview(showBackground = true)
@Composable
private fun QuizLoadingPreview() {
    ConjuQuizTheme { QuizScreen(QuizUiState(isLoading = true), {}, {}, {}, {}, {}) }
}

@Preview(showBackground = true)
@Composable
private fun QuizErrorPreview() {
    ConjuQuizTheme { QuizScreen(QuizUiState(isLoading = false, isError = true), {}, {}, {}, {}, {}) }
}