package com.androidaccelerator.p06.ch03.quiz

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.coroutines.delay

const val SECONDS = 10


/** 10 seconds for each question. */
// TODO: the clock is haunted. Four things are wrong here.
@Composable
fun QuizScreen(question: Int, sound: TickSound, onAnswer: () -> Unit, onTimeUp: (question: Int) -> Unit) {
    var left by remember { mutableIntStateOf(SECONDS) }
    LaunchedEffect(Unit) {
        while (left > 0) {
            delay(1_000)
            left--
        }
        onTimeUp(question)
    }
    sound.start()

    Column(Modifier.systemBarsPadding()) {
        Text("Question $question")
        Text("$left s left")
        Button(onClick = onAnswer) { Text("Answer") }
    }
}
