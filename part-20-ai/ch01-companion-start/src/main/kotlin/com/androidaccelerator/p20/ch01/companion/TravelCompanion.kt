package com.androidaccelerator.p20.ch01.companion

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class TravelCompanion(
    private val phone: TextModel,
    private val cloud: TextModel,
    private val maxPhoneChars: Int = 12_000,
    private val maxSilence: Duration = 3.seconds,
) {
    // TODO: This works in the demo. Read the nine criteria, and then make it work outside, too.
    fun summarize(diary: Diary): Flow<Summary> = flow {
        var text = ""
        cloud.answer(diary.text).collect { piece ->
            text += piece
            emit(Summary(text, Source.CLOUD, done = false))
        }
        emit(Summary(text, Source.CLOUD, done = true))
    }
}
