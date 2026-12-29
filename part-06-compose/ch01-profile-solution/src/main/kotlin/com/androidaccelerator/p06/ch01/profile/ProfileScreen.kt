package com.androidaccelerator.p06.ch01.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

private val Violet = Color(0xFF6D28D9)

@Composable
fun ProfileScreen(profile: Profile, onFollow: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize()) {
        Header(profile)
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text(profile.name, Modifier.padding(top = 16.dp).testTag("name"))
            Text(profile.bio, Modifier.padding(top = 4.dp).testTag("bio"))
        }
        Row(Modifier.padding(top = 24.dp).fillMaxWidth()) {
            Stat("Posts", profile.posts, Modifier.weight(1f))
            Stat("Followers", profile.followers, Modifier.weight(1f))
            Stat("Following", profile.following, Modifier.weight(1f))
        }
        FollowButton(onFollow, Modifier.padding(start = 16.dp, top = 24.dp, end = 16.dp))
    }
}

/** 160 of cover, and half of the avatar below it: 208 in total. */
@Composable
private fun Header(profile: Profile) {
    Box(Modifier.fillMaxWidth().height(208.dp)) {
        Box(Modifier.testTag("cover").fillMaxWidth().height(160.dp).background(Violet))
        Box(
            Modifier.align(Alignment.BottomStart).offset(x = 16.dp).testTag("avatar")
                .size(96.dp).clip(CircleShape).background(Color.LightGray),
            contentAlignment = Alignment.Center,
        ) { Text(profile.name.take(1)) }
    }
}

@Composable
private fun Stat(label: String, value: Int, modifier: Modifier) {
    Column(modifier.testTag(label), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$value")
        Text(label)
    }
}

/** From the outside to the inside: place, size, shape, tap, color. */
@Composable
private fun FollowButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.testTag("follow").fillMaxWidth().height(48.dp)
            .clip(RoundedCornerShape(24.dp)).clickable(onClick = onClick).background(Violet),
        contentAlignment = Alignment.Center,
    ) { Text("Follow", color = Color.White) }
}
