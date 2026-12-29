package com.androidaccelerator.p04.ch07.door

/** What the screen should do next, when the user taps "Take a photo". */
enum class Step { OpenCamera, AskSystem, ExplainFirst, OfferSettings }

/**
 * @param granted what checkSelfPermission() says
 * @param showRationale what shouldShowRequestPermissionRationale() says
 * @param refusedBefore the app has asked at least once, and the answer was no
 */
fun nextStep(granted: Boolean, showRationale: Boolean, refusedBefore: Boolean): Step = when {
    granted -> Step.OpenCamera
    showRationale -> Step.ExplainFirst          // one "no" so far: there's one more dialog
    refusedBefore -> Step.OfferSettings         // no rationale after a "no": the dialog won't come any more
    else -> Step.AskSystem                      // never asked
}
