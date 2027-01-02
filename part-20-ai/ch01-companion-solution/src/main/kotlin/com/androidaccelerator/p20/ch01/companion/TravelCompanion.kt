package com.androidaccelerator.p20.ch01.companion

import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.timeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@OptIn(FlowPreview::class)
class TravelCompanion(
    private val phone: TextModel,
    private val cloud: TextModel,
    private val maxPhoneChars: Int = 12_000,
    private val maxSilence: Duration = 3.seconds,
) {
    fun summarize(diary: Diary): Flow<Summary> = flow {
        val finished = helpers(diary).any { (model, source) -> tryWith(model, source, diary.text) }
        if (!finished) emit(Summary(firstSentence(diary.text), Source.NO_AI, done = true))
    }

    private fun helpers(diary: Diary): List<Pair<TextModel, Source>> = buildList {
        if (diary.text.length <= maxPhoneChars) add(phone to Source.PHONE)
        if (!diary.isPrivate) add(cloud to Source.CLOUD)
    }

    private suspend fun FlowCollector<Summary>.tryWith(model: TextModel, source: Source, diary: String): Boolean {
        val problem = tell(model, source, diary) ?: return true
        if (problem !is Busy || problem.retryAfter > maxSilence) return false
        delay(problem.retryAfter)
        return tell(model, source, diary) == null
    }

    /** Returns what went wrong, or null. Only errors of the model end up in `catch`, and not those of the screen. */
    private suspend fun FlowCollector<Summary>.tell(model: TextModel, source: Source, diary: String): Throwable? {
        var text = ""
        var problem: Throwable? = null
        flow {
            check(model.isReady()) { "The model isn't here." }
            emitAll(model.answer(diary))
        }.timeout(maxSilence).catch { problem = it }.collect { piece ->
            text += piece
            emit(Summary(text, source, done = false))
        }
        if (problem == null && text.isBlank()) problem = IllegalStateException("The model said nothing.")
        if (problem == null) emit(Summary(text, source, done = true))
        return problem
    }

    private fun firstSentence(text: String) = text.substringBefore(". ").removeSuffix(".") + "."
}
