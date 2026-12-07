package com.example.conjuquiz.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.conjuquiz.data.reps.LevelProgressRep
import com.example.conjuquiz.data.reps.LevelState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeVM @Inject constructor(rep: LevelProgressRep) : ViewModel() {
    val levels: StateFlow<List<LevelState>> = rep.observeLevels()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}