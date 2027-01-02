package com.androidaccelerator.p19.ch02.screen

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class MenuCardTest {
    @Test fun one_more_tells_the_host_the_new_number() = runComposeUiTest {
        val orders = mutableListOf<Int>()
        setContent { MenuCard("Soup", "$12.50", onOrder = { orders += it }) }
        onNodeWithText("One more").performClick()
        onNodeWithText("2 x Soup").assertExists()
        assertEquals(listOf(2), orders)
    }
}
