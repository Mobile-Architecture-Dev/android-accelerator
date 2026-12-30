package com.androidaccelerator.p13.ch04.paparazzi

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.ide.common.rendering.api.SessionParams.RenderingMode
import com.android.resources.NightMode
import com.androidaccelerator.p13.ch04.CinemaTheme
import com.androidaccelerator.p13.ch04.TicketCard
import com.androidaccelerator.p13.ch04.sampleTicket
import org.junit.Rule
import org.junit.Test

/** No activity, no Robolectric. It draws with the engine of the preview in Android Studio. */
class TicketCardShots {
    @get:Rule val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5,
        renderingMode = RenderingMode.SHRINK,
        maxPercentDifference = 0.01,
    )

    private fun shoot() = paparazzi.snapshot { CinemaTheme { TicketCard(sampleTicket, onBuy = {}) } }

    @Test fun light() = shoot()

    @Test fun dark() {
        paparazzi.unsafeUpdateConfig(DeviceConfig.PIXEL_5.copy(nightMode = NightMode.NIGHT))
        shoot()
    }

    @Test fun bigText() {
        paparazzi.unsafeUpdateConfig(DeviceConfig.PIXEL_5.copy(fontScale = 2f))
        shoot()
    }
}
