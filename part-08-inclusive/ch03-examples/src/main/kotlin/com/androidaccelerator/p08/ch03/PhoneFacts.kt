package com.androidaccelerator.p08.ch03

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun PhoneFacts() {
    val context = LocalContext.current
    val device = remember { context.deviceFacts() }
    val network = remember { context.networkFacts() }
    Column(Modifier.padding(16.dp)) {
        listOf("$device", "tier: ${device.tier()}", "$network", "data: ${network.dataUse()}").forEach {
            Text(it)
            Log.i("PhoneFacts", it)
        }
    }
}
