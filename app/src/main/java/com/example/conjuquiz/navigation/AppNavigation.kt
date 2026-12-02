package com.example.conjuquiz.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.example.conjuquiz.home.HomeScreen
import com.example.conjuquiz.quiz.ExitQuizDialogContent
import com.example.conjuquiz.quiz.QuizScreen
import com.example.conjuquiz.results.ResultsScreen
import com.example.conjuquiz.saved.RemoveSavedDialogContent
import com.example.conjuquiz.saved.SavedAnswersScreen
import com.example.conjuquiz.settings.SettingsScreen
import com.example.conjuquiz.verbs.VerbDetailScreen
import com.example.conjuquiz.verbs.VerbsScreen

// One item in the bottom navigation bar: the screen it opens, its label, and its icon.
private data class Tab(val key: NavKey, val label: String, val icon: ImageVector)

// The tabs shown in the bottom bar
private val tabs = listOf(
    Tab(Home, "Home", Icons.Filled.Home),
    Tab(SavedAnswers, "Saved", Icons.Filled.Star),
    Tab(Verbs, "Verbs", Icons.AutoMirrored.Filled.List),
)
/**
 * root of the apps navigation: the top bar, bottom bar, and the screen shown between them.
 * the theme state is owned by MainActivity and passed in here so the Settings screen
 * can display and change it.
 *
 * @param theme the currently selected theme ("System default", "Light", or "Dark")
 * @param onThemeChange called when the user picks a different theme in Settings
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    theme: String,
    onThemeChange: (String) -> Unit
) {
    // the back stack is the list of screens the user has navigated through
    // the last item is the screen currently showing. It starts at Home
    val backStack = rememberNavBackStack(Home)
    // the most recent tab screen in the backstack
    val currentTab = backStack.lastOrNull { key -> tabs.any { it.key == key } } ?: Home

    Scaffold(
        // top area
        topBar = {
            TopAppBar(
                title = { Text("ConjuQuiz") },
                actions = {
                    IconButton(onClick = { backStack.openSettings() }) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentTab == tab.key,
                        onClick = { backStack.goToTab(tab.key) },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        // shows whichever screen is on top of the back stack
        NavDisplay(
            backStack = backStack,
            modifier = Modifier.padding(innerPadding),
            onBack = { backStack.goBack() },
            sceneStrategy = remember { DialogSceneStrategy<NavKey>() },
            entryProvider = entryProvider {
                entry<Home> {
                    // starts a quiz by pushing a quiz screen at the chosen level
                    HomeScreen(onBeginQuiz = { level -> backStack.add(Quiz(level)) })
                }
                entry<Quiz> { key ->
                    QuizScreen(
                        level = key.level,
                        // when the quiz ends, swap it for the results screen so
                        // back doesn't return to a finished quiz. (Results id is hardcoded to 1L)
                        onFinished = { backStack.replaceTop(Results(1L)) }
                    )
                }
                entry<Results> { key ->
                    ResultsScreen(
                        resultId = key.resultId,
                        // replace results with a fresh quiz
                        onTryAgain = { backStack.replaceTop(Quiz(1)) },
                        onBackToHome = { backStack.popToHome() }
                    )
                }
                entry<SavedAnswers> {
                    // tapping remove opens a confirmation dialog for that saved item
                    SavedAnswersScreen(onRemove = { id -> backStack.add(RemoveSavedDialog(id)) })
                }
                entry<Verbs> {
                    // tapping a verb opens its detail screen
                    VerbsScreen(onVerbClick = { verb -> backStack.add(VerbDetail(verb)) })
                }
                entry<VerbDetail> { key ->
                    VerbDetailScreen(verb = key.verb)
                }
                entry<Settings> {
                    // passes the theme state down so Settings can show and change it
                    SettingsScreen(theme = theme, onThemeChange = onThemeChange)
                }

                // dialog shown when the user tries to leave a quiz in progress
                entry<ExitQuizDialog>(metadata = DialogSceneStrategy.dialog()) {
                    ExitQuizDialogContent(
                        onLeave = { backStack.popToHome() },
                        onStay = { backStack.pop() }
                    )
                }

                // dialog asking to confirm removing a saved answer.
                entry<RemoveSavedDialog>(metadata = DialogSceneStrategy.dialog()) {
                    RemoveSavedDialogContent(
                        onRemove = { backStack.pop() },
                        onCancel = { backStack.pop() }
                    )
                }
            }
        )
    }
}

// removes top screen
private fun MutableList<NavKey>.pop() {
    if (size > 1) removeAt(lastIndex)
}

// clears everything except first screen (home)
private fun MutableList<NavKey>.popToHome() {
    while (size > 1) removeAt(lastIndex)
}


// replaces the top screen with a different one
private fun MutableList<NavKey>.replaceTop(key: NavKey) {
    removeAt(lastIndex)
    add(key)
}

// handles back action, if a quiz is in progress, ask for confirmation with a dialog instead of leaving
private fun MutableList<NavKey>.goBack() {
    if (lastOrNull() is Quiz) add(ExitQuizDialog) else pop()
}

// switches to a bottom bar tab. blocked with confirmation dialog during a quiz.
private fun MutableList<NavKey>.goToTab(tab: NavKey) {
    if (lastOrNull() is Quiz) {
        add(ExitQuizDialog)
        return
    }

    // otherwise resets to home and then adds the tab on top
    popToHome()
    if (tab != Home) add(tab)
}

// opens the settings screen
private fun MutableList<NavKey>.openSettings() {
    if (lastOrNull() != Settings) add(Settings)
}