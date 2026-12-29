package com.androidaccelerator.p06.ch03.quiz

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.coroutines.delay

const val SECONDS = 10


/** 10 seconds for each question. */
@Composable
fun QuizScreen(question: Int, sound: TickSound, onAnswer: () -> Unit, onTimeUp: (question: Int) -> Unit) {
    val left = rememberCountdown(question, onTimeUp)
    TickWhileVisible(sound)

    Column(Modifier.systemBarsPadding()) {
        Text("Question $question")
        Text("$left s left")
        Button(onClick = onAnswer) { Text("Answer") }
    }
}

/** A new question is a new clock. A new callback isn't. */
@Composable
private fun rememberCountdown(question: Int, onTimeUp: (Int) -> Unit): Int {
    var left by remember(question) { mutableIntStateOf(SECONDS) }
    val latestOnTimeUp by rememberUpdatedState(onTimeUp)
    LaunchedEffect(question) {
        while (left > 0) {
            delay(1_000)
            left--
        }
        latestOnTimeUp(question)
    }
    return left
}

@Composable
private fun TickWhileVisible(sound: TickSound) {
    DisposableEffect(sound) {
        sound.start()
        onDispose { sound.release() }
    }
}
