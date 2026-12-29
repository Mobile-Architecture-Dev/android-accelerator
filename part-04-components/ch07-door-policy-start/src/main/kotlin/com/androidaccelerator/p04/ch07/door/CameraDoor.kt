package com.androidaccelerator.p04.ch07.door

/** What the screen should do next, when the user taps "Take a photo". */
enum class Step { OpenCamera, AskSystem, ExplainFirst, OfferSettings }

/**
 * @param granted what checkSelfPermission() says
 * @param showRationale what shouldShowRequestPermissionRationale() says
 * @param refusedBefore the app has asked at least once, and the answer was no
 */
fun nextStep(granted: Boolean, showRationale: Boolean, refusedBefore: Boolean): Step =
    // TODO Part B: after the second "no", this asks forever, and nothing happens on the screen.
    if (granted) Step.OpenCamera else Step.AskSystem
