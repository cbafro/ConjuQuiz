package com.example.conjuquiz.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.conjuquiz.ui.theme.ConjuQuizTheme

// these strings must match what MainActivity checks ("Dark", "Light", anything else = system)
private val themeOptions = listOf("System default", "Light", "Dark")

/**
 * the settings screen: theme picker and the daily reminder switch
 * the theme state is owned by MainActivity and passed in so picking an option here actually changes the theme
 * @param theme the currently selected theme
 * @param onThemeChange called with the new theme when the user taps an option
 */
@Composable
fun SettingsScreen(
    theme: String,
    onThemeChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // TODO: save this setting and schedule the actual notification
    var reminders by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.titleLarge)

        // theme section: one row per option
        Text("Theme", style = MaterialTheme.typography.titleMedium)
        themeOptions.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .selectable(
                        selected = theme == option,
                        onClick = { onThemeChange(option) },
                        role = Role.RadioButton
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // onClick is null because the row above already handles the click
                RadioButton(selected = theme == option, onClick = null)
                Text(option, modifier = Modifier.padding(start = 12.dp))
            }
        }
        HorizontalDivider()
        // reminder section: the whole row toggles the switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .toggleable(
                    value = reminders,
                    onValueChange = { reminders = it },
                    role = Role.Switch
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // label text takes up all the space the switch doesn't need
            Column(Modifier.weight(1f)) {
                Text("Daily practice reminder", style = MaterialTheme.typography.bodyLarge)
                Text("Get one notification a day", style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = reminders, onCheckedChange = null)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    ConjuQuizTheme { SettingsScreen(theme = "System default", onThemeChange = {}) }
}