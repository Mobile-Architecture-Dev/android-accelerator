package com.androidaccelerator.p16.bouncer

import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.LintFix
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.intellij.psi.PsiMethod
import org.jetbrains.uast.UCallExpression

/** Nobody reads the time directly. "Now" comes in as a `Clock`, so that a test can stop it (13.1). */
class WallClockDetector : Detector(), Detector.UastScanner {

    override fun getApplicableMethodNames() = listOf("now", "currentTimeMillis")

    override fun visitMethodCall(context: JavaContext, node: UCallExpression, method: PsiMethod) {
        val owner = method.containingClass?.qualifiedName ?: return
        val readsTheTime = when (method.name) {
            "currentTimeMillis" -> owner == "java.lang.System"
            else -> owner.startsWith("java.time.") && method.parameterList.parameters.none { it.type.canonicalText == "java.time.Clock" }
        }
        if (!readsTheTime) return
        context.report(ISSUE, node, context.getLocation(node), "Take a `Clock` as a parameter, and ask it for the time", useTheClock(node, method))
    }

    /** Only where the repair is certain: `now()` becomes `now(clock)`. Everything else needs a person. */
    private fun useTheClock(node: UCallExpression, method: PsiMethod): LintFix? {
        val type = node.receiver?.sourcePsi?.text // `Instant`, or `java.time.Instant`
        if (type == null || method.name != "now" || !method.parameterList.isEmpty) return null
        return fix().name("Use the clock").replace().all().with("$type.now(clock)").build()
    }

    companion object {
        val ISSUE = Issue.create(
            id = "WallClock",
            briefDescription = "Reads the time directly",
            explanation = """
                A test can't stop the real time. So "is the sale over?" is only tested correctly until the sale is over. \
                Take a `java.time.Clock` as a parameter, and call `Instant.now(clock)`. In the test, use `Clock.fixed(…)`.
                """,
            category = Category.CORRECTNESS,
            priority = 6,
            severity = Severity.ERROR,
            implementation = Implementation(WallClockDetector::class.java, Scope.JAVA_FILE_SCOPE),
        )
    }
}
