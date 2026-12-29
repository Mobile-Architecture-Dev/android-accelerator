package com.androidaccelerator.p05.ch06

import android.app.Activity

/** An empty stage. The tests put their views on it. */
open class HostActivity : Activity()

/** Its theme asks not to be edge-to-edge. With target 37, nobody listens. */
class OptOutActivity : HostActivity()
