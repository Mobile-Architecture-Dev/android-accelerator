package com.androidaccelerator.p16.bouncer

import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.intellij.psi.PsiMethod
import org.jetbrains.uast.UCallExpression

/** Nobody reads the time directly. "Now" comes in as a `Clock`, so that a test can stop it (13.1). */
class WallClockDetector : Detector(), Detector.UastScanner {

    override fun getApplicableMethodNames() = listOf("now")

    override fun visitMethodCall(context: JavaContext, node: UCallExpression, method: PsiMethod) {
        // TODO: this bouncer throws out everybody who's called "now". Look at the ID card, and not only at the name.
        context.report(ISSUE, node, context.getLocation(node), "Forbidden")
    }

    companion object {
        val ISSUE = Issue.create(
            id = "WallClock",
            briefDescription = "Reads the time directly",
            explanation = "Don't do this.",
            category = Category.CORRECTNESS,
            priority = 6,
            severity = Severity.ERROR,
            implementation = Implementation(WallClockDetector::class.java, Scope.JAVA_FILE_SCOPE),
        )
    }
}
