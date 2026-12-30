package com.androidaccelerator.p12.ch01

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.locationbutton.compose.LocationButton
import androidx.core.locationbutton.compose.LocationButtonTextType

/** Android 17 draws this button itself, so a tap on it really comes from the user. */
@Composable
fun NearMeButton(onAllowed: () -> Unit, onDenied: () -> Unit) {
    LocationButton(
        modifier = Modifier.width(260.dp).height(56.dp), // 👈 without a size, it takes all the space
        textType = LocationButtonTextType.UsePreciseLocation,
        onPermissionResult = { allowed -> if (allowed) onAllowed() else onDenied() },
    )
}
