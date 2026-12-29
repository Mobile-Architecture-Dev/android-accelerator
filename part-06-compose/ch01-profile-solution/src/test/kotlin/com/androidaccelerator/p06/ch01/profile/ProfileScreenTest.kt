package com.androidaccelerator.p06.ch01.profile

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The screen is 400 x 800, and 1 dp is 1 px. */
@RunWith(RobolectricTestRunner::class)
class ProfileScreenTest {
    @get:Rule val rule = createComposeRule()
    private var follows = 0

    @Before fun open() = rule.setContent { ProfileScreen(ada, onFollow = { follows++ }) }
    private fun bounds(tag: String) = rule.onNodeWithTag(tag).getUnclippedBoundsInRoot()

    @Test fun `the cover is at the top, 400 by 160`() {
        val cover = bounds("cover")
        assertEquals(listOf(0.dp, 0.dp, 400.dp, 160.dp), listOf(cover.left, cover.top, cover.width, cover.height))
    }

    @Test fun `half of the avatar lies on the cover`() {
        val avatar = bounds("avatar")
        assertEquals(listOf(16.dp, 112.dp, 96.dp, 96.dp), listOf(avatar.left, avatar.top, avatar.width, avatar.height))
    }

    @Test fun `the avatar is round`() {
        val pixels = rule.onNodeWithTag("avatar").captureToImage().toPixelMap()
        assertNotEquals("the corner belongs to the page", pixels[pixels.width / 2, 4], pixels[1, pixels.height - 2])
    }

    @Test fun `name and bio keep their distance`() {
        val (avatar, name, bio) = listOf("avatar", "name", "bio").map(::bounds)
        assertEquals(16.dp, name.left)
        assertEquals(avatar.bottom + 16.dp, name.top)
        assertEquals(name.bottom + 4.dp, bio.top)
    }

    @Test fun `three stats share the width`() {
        val stats = listOf("Posts", "Followers", "Following").map(::bounds)
        assertEquals(400f, stats.last().right.value, 1f)
        stats.forEach { assertEquals(400f / 3, it.width.value, 1f) }
        assertEquals(bounds("bio").bottom + 24.dp, stats.first().top)
    }

    @Test fun `the button has the right size`() {
        val button = bounds("follow")
        assertEquals(listOf(16.dp, 368.dp, 48.dp), listOf(button.left, button.width, button.height))
        assertEquals(bounds("Posts").bottom + 24.dp, button.top)
    }

    @Test fun `the button is violet up to the edge, and can be tapped there`() {
        val node = rule.onNodeWithTag("follow")
        val pixels = node.captureToImage().toPixelMap()
        assertEquals(Color(0xFF6D28D9), pixels[pixels.width / 2, 1])
        node.performTouchInput { click(Offset(centerX, 2f)) }
        rule.runOnIdle { assertEquals(1, follows) }
    }
}
