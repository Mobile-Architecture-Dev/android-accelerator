package com.androidaccelerator.p09.ch05

/** State machine: which states are there, and which way leads from one to the next? */
sealed interface Download {
    data object Idle : Download
    data class Running(val percent: Int) : Download
    data class Paused(val percent: Int) : Download
    data object Done : Download
}

enum class Button { Start, Pause, Resume, Cancel }

/** null means: from here, this button leads nowhere. So the UI doesn't have to show it. */
fun Download.after(button: Button): Download? = when (this) {
    Download.Idle -> if (button == Button.Start) Download.Running(0) else null
    is Download.Running -> when (button) { Button.Pause -> Download.Paused(percent); Button.Cancel -> Download.Idle; else -> null }
    is Download.Paused -> when (button) { Button.Resume -> Download.Running(percent); Button.Cancel -> Download.Idle; else -> null }
    Download.Done -> null
}

fun Download.buttons() = Button.entries.filter { after(it) != null }
