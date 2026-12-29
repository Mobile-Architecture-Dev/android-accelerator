package com.androidaccelerator.p06.ch01

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@Composable
fun PaddingFirst() = Box(
    Modifier.testTag("box").size(100.dp).padding(20.dp).background(Color.Red),       // red: 60 x 60
)

@Composable
fun BackgroundFirst() = Box(
    Modifier.testTag("box").size(100.dp).background(Color.Red).padding(20.dp),       // red: 100 x 100
)

@Composable
fun SmallTapArea(onTap: () -> Unit) = Box(
    Modifier.size(100.dp).padding(20.dp).clickable(onClick = onTap),
)

@Composable
fun LargeTapArea(onTap: () -> Unit) = Box(
    Modifier.size(100.dp).clickable(onClick = onTap).padding(20.dp),
)

/** The first size wins. The second one only gets what the first one allows. */
@Composable
fun TwoSizes() = Box(Modifier.size(100.dp).size(50.dp).testTag("box"))
