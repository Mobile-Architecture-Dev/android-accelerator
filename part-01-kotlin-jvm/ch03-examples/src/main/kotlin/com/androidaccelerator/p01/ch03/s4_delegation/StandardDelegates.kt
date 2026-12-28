package com.androidaccelerator.p01.ch03.s4_delegation

import kotlin.properties.Delegates

class DownloadState(settings: Map<String, Any>) {
    val changes = mutableListOf<String>()

    var progress: Int by Delegates.observable(0) { property, old, new ->
        changes += "${property.name}: $old -> $new"
    }
    var maxParallel: Int by Delegates.vetoable(2) { _, _, new -> new in 1..4 }
    val wifiOnly: Boolean by settings                       // reads settings["wifiOnly"]
}
