package com.example.conjuquiz.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.conjuquiz.data.reps.LevelState
import com.example.conjuquiz.ui.theme.ConjuQuizTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card

/**
 * the home screen: a welcome message, the level picker, and the button to start a quiz
 * @param onBeginQuiz called with the selected level number when the user taps "Begin Quiz"
 */
@Composable
fun HomeScreen(
    levels: List<LevelState>,
    onBeginQuiz: (level: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // the level the user has picked, starts at level 1
    var selected by rememberSaveable { mutableIntStateOf(1) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Welcome to ConjuQuiz", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text(
            "Test your French conjugations by filling in the blank with the correct conjugation.",
            style = MaterialTheme.typography.bodyLarge
        )
        // level picker: one tile per level, stacked inside a card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Levels", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                levels.forEach { level ->
                    LevelCard(
                        level = level,
                        selected = level.number == selected,
                        onClick = { selected = level.number },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        Text("Level $selected", style = MaterialTheme.typography.titleMedium)
        // starts the quiz at the selected level
        Button(
            onClick = { onBeginQuiz(selected) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        ) {
            Text("Begin Quiz")
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
        }
    }
}

/**
 * a single tappable level card showing the level number and its verb
 * locked levels are disabled and can't be selected
 * @param selected whether this is the currently picked level (draws a highlighted border)
 * @param onClick called when the user taps an unlocked card
 */
@Composable
private fun LevelCard(
    level: LevelState,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val description = if (level.unlocked) {
        "Level ${level.number}, ${level.verb}"
    } else {
        "Level ${level.number}, ${level.verb}, locked"
    }
    OutlinedCard(
        onClick = onClick,
        enabled = level.unlocked,
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .heightIn(min = 72.dp)
            .semantics { contentDescription = description }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // round badge: level number, or a lock
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(if (level.unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (level.unlocked) {
                    Text("${level.number}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.surface)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(level.verb, style = MaterialTheme.typography.titleMedium)
                if (level.unlocked && level.bestPercent > 0) {
                    Text("Best: ${level.bestPercent}%", style = MaterialTheme.typography.labelMedium)
                }
            }
            if (selected) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    ConjuQuizTheme {
        HomeScreen(
            levels = listOf(
                LevelState(1, "Avoir", true, 80),
                LevelState(2, "Aller", false, 0)
            ),
            onBeginQuiz = {}
        )
    }
}