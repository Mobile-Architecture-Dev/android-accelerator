package com.androidaccelerator.p06.ch11

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.launch

/** The rules of the screen. A test needs no screen for them. */
@Stable
class LoginState(private val check: suspend (pin: String) -> Boolean) {
    var pin by mutableStateOf("")
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    val canLogIn get() = pin.length == 4 && !busy

    fun type(text: String) { pin = text.filter(Char::isDigit).take(4) }

    suspend fun logIn() {
        busy = true
        message = if (check(pin)) "Welcome" else "Wrong PIN"
        busy = false
    }
}

@Composable
fun LoginScreen(state: LoginState) {
    val scope = rememberCoroutineScope()
    Column(Modifier.systemBarsPadding()) {
        OutlinedTextField(state.pin, state::type, label = { Text("PIN") })
        Button(onClick = { scope.launch { state.logIn() } }, enabled = state.canLogIn) { Text("Log in") }
        if (state.busy) CircularProgressIndicator(Modifier.semantics { contentDescription = "Checking" })
        state.message?.let { Text(it) }
    }
}
