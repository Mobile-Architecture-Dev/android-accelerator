package com.androidaccelerator.p02.ch05.s6_events.fixed

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LoginState(val name: String = "", val openHome: Boolean = false)

class LoginModel {
    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    fun onLoggedIn(name: String) = _state.update { it.copy(name = name, openHome = true) }

    /** The screen calls this after it has navigated. */
    fun onHomeOpened() = _state.update { it.copy(openHome = false) }
}
