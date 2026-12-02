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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.conjuquiz.ui.components.ConfirmDialog
import com.example.conjuquiz.ui.components.ErrorView
import com.example.conjuquiz.ui.components.LoadingView
import com.example.conjuquiz.ui.components.ScreenStatus
import com.example.conjuquiz.ui.theme.ConjuQuizTheme

// create a data class to hold the information for each question
// each question has a sentence, verb, and the correct answer
private data class Question(val sentence: String, val verb: String, val answer: String)

// create a list of quiz questions for user to fill in the blank with proper conjugated verb
private val sampleQuestions = listOf(
    Question("Je ____ des allergies au pollen.", "avoir", "ai"),
    Question("Tu ____ un chat.", "avoir", "as"),
    Question("Nous ____ faim.", "avoir", "avons"),
    Question("Ils ____ deux frères.", "avoir", "ont"),
)

// main quiz screen
@Composable
fun QuizScreen(
    level: Int, // difficulty level of the quiz
    onFinished: () -> Unit, // function called when the quiz is finished
    modifier: Modifier = Modifier,
    status: ScreenStatus = ScreenStatus.Content, // current screen status
    onRetry: () -> Unit = {} // function called when the user retries
) {

    // checks the current status to decide what to display
    when (status) {
        // displays a loading message while questions are loading
        ScreenStatus.Loading -> LoadingView("Loading question…", modifier)
        // displays an error if loading fails
        ScreenStatus.Error -> ErrorView("Error loading question", onRetry, modifier)
        // displays the quiz when content is ready or empty
        ScreenStatus.Content, ScreenStatus.Empty -> QuizContent(level, onFinished, modifier)
    }
}

// displays the actual quiz questions and handles the users answers
@Composable
private fun QuizContent(level: Int, onFinished: () -> Unit, modifier: Modifier = Modifier) {
    // keeps track of which question the user is currently answering
    // starts at question 0, the first question
    var index by rememberSaveable { mutableIntStateOf(0) }
    // stores the answer typed by the user
    var answer by rememberSaveable { mutableStateOf("") }
    // tracks whether the user has submitted their answer
    var checked by rememberSaveable { mutableStateOf(false) }
    // tracks whether the user has saved the current question
    var saved by rememberSaveable { mutableStateOf(false) }

    // gets the current question from the question list using its index
    val question = sampleQuestions[index]

    // checks if the users answer matches the correct answer
    val correct = answer.trim().equals(question.answer, ignoreCase = true)

    // checks whether the current question is the last question on the list
    val isLast = index == sampleQuestions.lastIndex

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
            "Level $level · Question ${index + 1} of ${sampleQuestions.size}",
            style = MaterialTheme.typography.titleMedium
        )

        // displays the sentence and the french verb being conjugated
        Text("${question.sentence} (${question.verb})", style = MaterialTheme.typography.headlineSmall)

        // creates a text field where user can enter their answer
        OutlinedTextField(
            value = answer,
            onValueChange = { answer = it },
            label = { Text("Type answer") },
            singleLine = true,
            enabled = !checked,
            modifier = Modifier.fillMaxWidth()
        )
        // checks whether user has submitted their answer yet
        if (!checked) {

            // displays submit button before answer is checked
            Button(
                onClick = { checked = true },
                enabled = answer.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Submit") }
        } else {
            // displays whether the answer was correct or incorrect
            FeedbackRow(correct = correct, correctAnswer = question.answer)

            // displays the next question or see results button
            Button(
                onClick = {
                    // if it is the last question, call onFinished() otherwise
                    if (isLast) {
                        onFinished()
                    } else {
                        // move to next question, clear textbox, allow user to submit another answer
                        index++
                        answer = ""
                        checked = false
                        saved = false
                    }
                },
                modifier = Modifier.fillMaxWidth()
                // if it is the users last question, show the option to see results
            ) { Text(if (isLast) "See results" else "Next question") }
            if (correct) {
                OutlinedButton(
                    onClick = { saved = true },
                    enabled = !saved,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (saved) "Saved" else "Save question") }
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

@Preview(showBackground = true)
@Composable
private fun QuizContentPreview() {
    ConjuQuizTheme { QuizScreen(level = 1, onFinished = {}) }
}

@Preview(showBackground = true)
@Composable
private fun QuizLoadingPreview() {
    ConjuQuizTheme { QuizScreen(level = 1, onFinished = {}, status = ScreenStatus.Loading) }
}

@Preview(showBackground = true)
@Composable
private fun QuizErrorPreview() {
    ConjuQuizTheme { QuizScreen(level = 1, onFinished = {}, status = ScreenStatus.Error) }
}