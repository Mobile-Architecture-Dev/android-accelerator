package com.androidaccelerator.p16.lint

import com.android.tools.lint.client.api.IssueRegistry
import com.android.tools.lint.client.api.Vendor
import com.android.tools.lint.detector.api.CURRENT_API

/** The list of our rules. Lint asks for it. */
class TeamRegistry : IssueRegistry() {
    override val issues = listOf(HardcodedDispatcherDetector.ISSUE, ExportedReasonDetector.ISSUE)
    override val api = CURRENT_API
    override val minApi = 14
    override val vendor = Vendor(vendorName = "Android Accelerator, Part 16", feedbackUrl = "https://github.com/Mobile-Architecture-Dev/android-accelerator/issues")
}
