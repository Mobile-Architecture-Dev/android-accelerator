package com.androidaccelerator.p14.ch03.court

import kotlin.math.ceil

class FrameCourt : Court {
    private fun end(f: Frame) = f.uiStart + f.uiDur + f.renderDur + f.gpuDur

    override fun overrun(frame: Frame) = end(frame) - frame.deadline

    override fun judge(frame: Frame): Guilty {
        val late = overrun(frame)
        if (late <= 0) return when {
            !frame.shownLate -> Guilty.NOBODY
            frame.queued > 0 -> Guilty.FULL_QUEUE
            else -> Guilty.THE_SYSTEM
        }
        // Would it have been on time without the delay at the start? Then it isn't the frame's own fault.
        if (frame.uiStart >= late && frame.uiStart > frame.uiDur) return Guilty.LATE_START
        return listOf(Guilty.UI_THREAD to frame.uiDur, Guilty.RENDER_THREAD to frame.renderDur, Guilty.GPU to frame.gpuDur)
            .maxBy { it.second }.first
    }

    override fun report(frames: List<Frame>): Report {
        val sorted = frames.map(::overrun).sorted()
        fun p(percent: Int) = sorted[(ceil(percent / 100.0 * sorted.size).toInt() - 1).coerceAtLeast(0)]
        val guilty = frames.map(::judge).filter { it != Guilty.NOBODY }
        val worst = guilty.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key ?: Guilty.NOBODY
        return Report(frames.size, guilty.size, p(50), p(90), p(99), worst)
    }
}
