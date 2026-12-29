package com.androidaccelerator.p06.ch01.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

private val Violet = Color(0xFF6D28D9)

/**
 * The design, in dp. The page is as wide as the screen.
 *
 *  - Cover:  full width, 160 high, violet, at the very top
 *  - Avatar: a circle, 96 x 96, starts 16 from the left. Half of it lies on the cover
 *  - Name:   16 below the avatar, 16 from the left. Bio: 4 below the name
 *  - Stats:  three columns, all of the same width, 24 below the bio
 *  - Button: 16 from the left and right, 48 high, 24 below the stats.
 *            All of it can be tapped, and the corners are round
 */
// TODO: this version has everything on the page, and nothing in the right place.
@Composable
fun ProfileScreen(profile: Profile, onFollow: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.systemBarsPadding()) {
        Box(Modifier.testTag("cover").fillMaxWidth().background(Violet)) { Text("Cover") }
        Box(Modifier.testTag("avatar").background(Color.Gray)) { Text(profile.name.take(1)) }
        Text(profile.name, Modifier.testTag("name").padding(16.dp))
        Text(profile.bio, Modifier.testTag("bio"))
        Row {
            Stat("Posts", profile.posts)
            Stat("Followers", profile.followers)
            Stat("Following", profile.following)
        }
        Box(Modifier.testTag("follow").padding(16.dp).background(Violet).clickable(onClick = onFollow)) {
            Text("Follow", color = Color.White)
        }
    }
}

@Composable
private fun Stat(label: String, value: Int, modifier: Modifier = Modifier) {
    Column(modifier.testTag(label)) {
        Text("$value")
        Text(label)
    }
}
