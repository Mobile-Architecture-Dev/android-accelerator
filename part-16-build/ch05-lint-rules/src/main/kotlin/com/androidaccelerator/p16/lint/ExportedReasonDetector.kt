package com.androidaccelerator.p16.lint

import com.android.SdkConstants.ANDROID_URI
import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.android.tools.lint.detector.api.XmlContext
import org.w3c.dom.Attr
import org.w3c.dom.Comment
import org.w3c.dom.Element
import org.w3c.dom.Node

/** `exported="true"` is a door to the outside (15.1). Whoever opens one writes down why. */
class ExportedReasonDetector : Detector(), Detector.XmlScanner {
    override fun getApplicableAttributes() = listOf("exported")

    override fun visitAttribute(context: XmlContext, attribute: Attr) {
        val component = attribute.ownerElement
        if (attribute.namespaceURI != ANDROID_URI || attribute.value != "true") return
        if (component.isLauncher() || component.hasCommentAbove()) return
        context.report(ISSUE, attribute, context.getLocation(attribute), "Why is this open for other apps? Write a comment above the component")
    }

    private fun Element.isLauncher(): Boolean {
        val categories = getElementsByTagName("category")
        return (0 until categories.length).any {
            (categories.item(it) as Element).getAttributeNS(ANDROID_URI, "name") == "android.intent.category.LAUNCHER"
        }
    }

    private fun Element.hasCommentAbove() =
        generateSequence(previousSibling) { it.previousSibling }.firstOrNull { it.nodeType != Node.TEXT_NODE } is Comment

    companion object {
        val ISSUE = Issue.create(
            id = "ExportedWithoutReason",
            briefDescription = "Exported component without a reason",
            explanation = "Every app on the phone can start an exported component. A comment above it says who needs that, and helps in the next review.",
            category = Category.SECURITY,
            priority = 7,
            severity = Severity.WARNING,
            implementation = Implementation(ExportedReasonDetector::class.java, Scope.MANIFEST_SCOPE),
        )
    }
}
