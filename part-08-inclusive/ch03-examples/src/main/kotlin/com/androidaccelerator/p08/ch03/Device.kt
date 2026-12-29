package com.androidaccelerator.p08.ch03

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.core.performance.DefaultDevicePerformance

/** What we can find out about a phone, without asking for its name. */
data class DeviceFacts(val lowRam: Boolean, val ramGb: Float, val heapMb: Int, val performanceClass: Int)

fun Context.deviceFacts(): DeviceFacts {
    val manager = getSystemService(ActivityManager::class.java)
    val memory = ActivityManager.MemoryInfo().also(manager::getMemoryInfo)
    val ram = if (Build.VERSION.SDK_INT >= 34) memory.advertisedMem else memory.totalMem // 👈 what it says on the box
    return DeviceFacts(
        lowRam = manager.isLowRamDevice,
        ramGb = ram / 1_073_741_824f,
        heapMb = manager.memoryClass,
        performanceClass = DefaultDevicePerformance().mediaPerformanceClass, // 0 means: none declared
    )
}

enum class Tier { Basic, Standard, High }

/** The limits are ours, not Google's. They belong in the remote config, together with the way back. */
fun DeviceFacts.tier(): Tier = when {
    lowRam || ramGb <= 4f -> Tier.Basic
    performanceClass >= Build.VERSION_CODES.TIRAMISU || ramGb >= 8f -> Tier.High
    else -> Tier.Standard
}
