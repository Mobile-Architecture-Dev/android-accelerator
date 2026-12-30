package com.androidaccelerator.p13.ch04

import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.dropbox.differ.SimpleImageComparator
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.ParameterizedRobolectricTestRunner.Parameters
import org.robolectric.RuntimeEnvironment

/** One place for the rules. Then nobody writes "just 5 %" into a single test. */
val strict = RoborazziOptions(
    compareOptions = RoborazziOptions.CompareOptions(
        changeThreshold = 0.0001f, // 0.01 % of the pixels
        imageComparator = SimpleImageComparator(maxDistance = 0.007f),
    ),
)

enum class Shot(val qualifiers: String, val fontScale: Float = 1f, val ticket: Ticket = sampleTicket) {
    Light("w360dp-h200dp-notnight"),
    Dark("w360dp-h200dp-night"),
    Arabic("ar-ldrtl-w360dp-h200dp", ticket = Ticket("الطريق الطويل", "٨:١٥ م", "٤٥ درهم")),
    BigText("w360dp-h320dp", fontScale = 2f),
    SoldOut("w360dp-h200dp", ticket = sampleTicket.copy(soldOut = true)),
}

/** Five pictures that each show something new. Not 5 x 5 combinations. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class TicketCardShots(private val shot: Shot) {
    @get:Rule val rule = createComposeRule()

    @Test fun ticketCard() {
        RuntimeEnvironment.setQualifiers("+${shot.qualifiers}")
        RuntimeEnvironment.setFontScale(shot.fontScale)
        rule.setContent { CinemaTheme { TicketCard(shot.ticket, onBuy = {}) } }
        rule.onNode(isRoot()).captureRoboImage("src/test/goldens/ticket_${shot.name}.png", strict)
    }

    companion object {
        @JvmStatic @Parameters(name = "{0}") fun shots() = Shot.entries.map { arrayOf(it) }
    }
}
