package com.androidaccelerator.p16.lint

import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiMember
import org.jetbrains.kotlin.psi.KtParameter
import org.jetbrains.kotlin.psi.psiUtil.getParentOfType
import org.jetbrains.uast.UElement
import org.jetbrains.uast.UReferenceExpression

/** `Dispatchers.IO` in the middle of a class can't be replaced in a test (2.7). As the default of a parameter, it can. */
class HardcodedDispatcherDetector : Detector(), Detector.UastScanner {

    /** Lint calls us only for references with these names. That's why it's fast. */
    override fun getApplicableReferenceNames() = listOf("IO", "Default")

    override fun visitReference(context: JavaContext, reference: UReferenceExpression, referenced: PsiElement) {
        val owner = (referenced as? PsiMember)?.containingClass?.qualifiedName
        if (owner != "kotlinx.coroutines.Dispatchers") return // Somebody else's IO
        if (reference.isDefaultOfAParameter()) return
        context.report(ISSUE, reference, context.getLocation(reference), "Take the dispatcher as a parameter, so that a test can replace it")
    }

    /** UAST doesn't show the default values of a constructor, so we look into the Kotlin tree below it. */
    private fun UElement.isDefaultOfAParameter() = sourcePsi?.getParentOfType<KtParameter>(strict = true) != null

    companion object {
        val ISSUE = Issue.create(
            id = "HardcodedDispatcher",
            briefDescription = "Hard-coded dispatcher",
            explanation = """
                A test can't replace `Dispatchers.IO` if it's written in the middle of a class. The test then runs on real threads, \
                and sometimes fails. Take it as a parameter instead: `class Repo(private val io: CoroutineDispatcher = Dispatchers.IO)`.
                """,
            category = Category.CORRECTNESS,
            priority = 6,
            severity = Severity.ERROR,
            implementation = Implementation(HardcodedDispatcherDetector::class.java, Scope.JAVA_FILE_SCOPE),
        )
    }
}
