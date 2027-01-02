package com.androidaccelerator.p21.ch14

/** Where an answer came from. Without this, nobody can explain a strange screen. */
enum class Source { SERVER, LAST_TIME, DEFAULT }
data class Answer(val variant: String, val source: Source)

class FlagClient(
    private val defaults: Map<String, String>,
    private val lastTime: Map<String, String>,
    private val expose: (flag: String, variant: String) -> Unit,
) {
    private var fromServer: Map<String, String>? = null
    private val frozen = mutableMapOf<String, Answer>()
    private val exposed = mutableSetOf<String>()

    fun onFetched(values: Map<String, String>) {
        fromServer = values
    }

    /** The first answer counts until the app is closed. Never waits, never throws. */
    fun get(flag: String): String {
        val answer = frozen.getOrPut(flag) { lookUp(flag) }
        if (answer.source != Source.DEFAULT && exposed.add(flag)) expose(flag, answer.variant)
        return answer.variant
    }

    /** For the debug screen. Looks, and doesn't count as an exposure. */
    fun explain(flag: String): Answer = frozen[flag] ?: lookUp(flag)

    private fun lookUp(flag: String): Answer =
        fromServer?.get(flag)?.let { Answer(it, Source.SERVER) }
            ?: lastTime[flag]?.let { Answer(it, Source.LAST_TIME) }
            ?: Answer(defaults[flag] ?: "off", Source.DEFAULT)
}
