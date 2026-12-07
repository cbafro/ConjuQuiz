package com.example.conjuquiz.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HomeRoute(onBeginQuiz: (Int) -> Unit, viewModel: HomeVM = hiltViewModel()) {
    val levels by viewModel.levels.collectAsStateWithLifecycle()
    HomeScreen(levels = levels, onBeginQuiz = onBeginQuiz)
}