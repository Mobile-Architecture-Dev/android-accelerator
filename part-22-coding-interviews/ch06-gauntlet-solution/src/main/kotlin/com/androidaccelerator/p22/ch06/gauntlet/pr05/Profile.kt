package com.androidaccelerator.p22.ch06.gauntlet.pr05

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * PR 5: "Loads name and picture at the same time. Twice as fast!"
 */
data class ProfileState(val name: String? = null, val picture: String? = null)

class ProfileViewModel(private val loadName: suspend () -> String, private val loadPicture: suspend () -> String) : ViewModel() {
    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    fun load() {
        viewModelScope.launch { val name = loadName(); _state.update { it.copy(name = name) } } // 👈 first wait, then read
        viewModelScope.launch { val picture = loadPicture(); _state.update { it.copy(picture = picture) } }
    }
}
