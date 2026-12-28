package com.androidaccelerator.p02.ch07.s3_flows

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ScoreViewModel(scores: Flow<Int>) : ViewModel() {
    val label: StateFlow<String> = scores
        .map { "$it points" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "No game yet")
}
