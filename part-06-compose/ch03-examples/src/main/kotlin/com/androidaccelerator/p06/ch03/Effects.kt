package com.androidaccelerator.p06.ch03

import androidx.compose.material3.Button
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** ❌ Keeps the first callback forever. */
@Composable
fun StaleTimer(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(3_000)
        onTimeout()
    }
}

/** ❌ Always the right callback, but each new one starts the clock again. */
@Composable
fun RestartingTimer(onTimeout: () -> Unit) {
    LaunchedEffect(onTimeout) {
        delay(3_000)
        onTimeout()
    }
}

/** ✅ One clock, and the latest callback. */
@Composable
fun Timer(onTimeout: () -> Unit) {
    val latest by rememberUpdatedState(onTimeout)
    LaunchedEffect(Unit) {
        delay(3_000)
        latest()
    }
}

/** From a click, there's no effect needed. There's a scope for it. */
@Composable
fun ClickTimer(onTimeout: () -> Unit) {
    val scope = rememberCoroutineScope()
    Button(onClick = { scope.launch { delay(3_000); onTimeout() } }) { Text("Start") }
}

@Composable
fun OnScreenEvents(onEvent: (Lifecycle.Event) -> Unit) {
    val owner = LocalLifecycleOwner.current
    val latest by rememberUpdatedState(onEvent)
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event -> latest(event) }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
}

/** The message is a part of the state. When it's been shown, the owner is told. */
@Composable
fun MessageEffect(message: String?, host: SnackbarHostState, onShown: () -> Unit) {
    val latest by rememberUpdatedState(onShown)
    LaunchedEffect(message, host) {
        if (message == null) return@LaunchedEffect
        host.showSnackbar(message)
        latest()
    }
}
