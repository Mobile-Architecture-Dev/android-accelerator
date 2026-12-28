package com.androidaccelerator.p02.ch05.collect

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class PlaceViewModel(gps: Flow<Int>) : ViewModel() {
    val place: StateFlow<Int> = gps.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)
}
