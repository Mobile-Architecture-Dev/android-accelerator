package com.androidaccelerator.p05.ch03.detective

import android.app.Activity
import android.os.Bundle
import android.view.Choreographer
import android.view.View

/** Three screens that stutter, each one for a different reason. Start with: --es case A */
class CaseActivity : Activity() {
    lateinit var scene: View
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        scene = when (intent.getStringExtra("case")) {
            "B" -> CaseB(this)
            "C" -> CaseC(this)
            else -> CaseA(this)
        }
        setContentView(scene)
        Choreographer.getInstance().postFrameCallback(::tick)
    }

    /** Keeps the scene moving, one picture per frame. */
    private fun tick(@Suppress("UNUSED_PARAMETER") frameTimeNanos: Long) {
        if (isDestroyed) return
        scene.invalidate()
        Choreographer.getInstance().postFrameCallback(::tick)
    }
}
