package com.androidaccelerator.p16.bouncer

import com.android.tools.lint.client.api.IssueRegistry
import com.android.tools.lint.client.api.Vendor
import com.android.tools.lint.detector.api.CURRENT_API

class BouncerRegistry : IssueRegistry() {
    override val issues = listOf(WallClockDetector.ISSUE)
    override val api = CURRENT_API
    override val vendor = Vendor(vendorName = "Android Accelerator, Part 16")
}
