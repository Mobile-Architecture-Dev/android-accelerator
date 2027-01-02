package com.androidaccelerator.p20.ch01.companion

import kotlinx.coroutines.flow.Flow
import kotlin.time.Duration

interface TextModel {
    /** A cheap question: may I ask you now? */
    suspend fun isReady(): Boolean

    /** Each item is the next piece of the answer. Throws [Busy], [Exhausted], or any other exception. */
    fun answer(text: String): Flow<String>
}

/** Too many requests at the moment. Ask again after [retryAfter]. */
class Busy(val retryAfter: Duration) : Exception()

/** The app has used up its share of the battery for today. Don't ask again. */
class Exhausted : Exception()

enum class Source { PHONE, CLOUD, NO_AI }

/** What the screen shows. [text] is always the whole text so far, and not only the new piece. */
data class Summary(val text: String, val from: Source, val done: Boolean)

data class Diary(val text: String, val isPrivate: Boolean)
