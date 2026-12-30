package com.androidaccelerator.p13.ch02

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

interface Weather {
    /** From 0 to 100. */
    suspend fun chanceOfRain(city: String): Int
    fun report(text: String)
}

sealed interface UmbrellaState {
    data object Looking : UmbrellaState
    data class Answer(val takeUmbrella: Boolean) : UmbrellaState
    data object NoIdea : UmbrellaState
}

class UmbrellaViewModel(private val weather: Weather) : ViewModel() {
    private val _state = MutableStateFlow<UmbrellaState>(UmbrellaState.Looking)
    val state = _state.asStateFlow()

    fun ask(city: String) {
        viewModelScope.launch {
            _state.value = UmbrellaState.Looking
            _state.value = try {
                UmbrellaState.Answer(weather.chanceOfRain(city) >= 40)
            } catch (e: IOException) {
                UmbrellaState.NoIdea
            }
        }
    }
}
