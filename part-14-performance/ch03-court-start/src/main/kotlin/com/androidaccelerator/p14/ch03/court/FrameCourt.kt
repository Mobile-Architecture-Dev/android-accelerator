package com.androidaccelerator.p14.ch03.court

/** The old judge: above 16 ms, it's always the UI thread. */
class FrameCourt : Court {
    override fun overrun(frame: Frame) = frame.uiDur - 16.0

    override fun judge(frame: Frame) = if (overrun(frame) > 0) Guilty.UI_THREAD else Guilty.NOBODY

    override fun report(frames: List<Frame>): Report {
        val average = frames.map(::overrun).average() // TODO: averages hide everything that matters
        return Report(frames.size, frames.count { overrun(it) > 0 }, average, average, average, Guilty.UI_THREAD)
    }
}
