package com.androidaccelerator.p08.ch03

import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetTest {
    private val phone = DeviceFacts(lowRam = false, ramGb = 6f, heapMb = 256, performanceClass = 0)

    @Test fun `three tiers`() {
        assertEquals(Tier.Basic, phone.copy(ramGb = 4f).tier())
        assertEquals(Tier.Basic, phone.copy(ramGb = 12f, lowRam = true).tier())
        assertEquals(Tier.Standard, phone.tier())
        assertEquals(Tier.High, phone.copy(ramGb = 12f).tier())
        assertEquals(Tier.High, phone.copy(performanceClass = 34).tier())
    }

    @Test fun `the data saver wins over everything`() {
        assertEquals(DataUse.Minimal, NetworkFacts(metered = false, dataSaver = true, downKbps = 100_000).dataUse())
        assertEquals(DataUse.Careful, NetworkFacts(metered = true, dataSaver = false, downKbps = 100_000).dataUse())
        assertEquals(DataUse.Careful, NetworkFacts(metered = false, dataSaver = false, downKbps = 200).dataUse())
        assertEquals(DataUse.Free, NetworkFacts(metered = false, dataSaver = false, downKbps = 50_000).dataUse())
    }

    @Test fun `a photo is small as a file, and huge in memory`() {
        assertEquals(48_000_000L, bitmapBytes(4000, 3000)) // 48 MB for a file of perhaps 3 MB
        assertEquals(270_000L, bitmapBytes(300, 225)) // what a small picture in a list needs
    }

    @Test fun `three megabytes on a slow network`() {
        assertEquals(240.0, transferSeconds(3_000_000, kbps = 100), 0.01) // four minutes
        assertEquals(0.48, transferSeconds(3_000_000, kbps = 50_000), 0.01)
    }
}
