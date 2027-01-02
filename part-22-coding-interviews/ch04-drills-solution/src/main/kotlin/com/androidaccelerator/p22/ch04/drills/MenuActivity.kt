package com.androidaccelerator.p22.ch04.drills

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.androidaccelerator.p22.ch04.drills.cart.CartActivity
import com.androidaccelerator.p22.ch04.drills.catalog.CatalogActivity
import com.androidaccelerator.p22.ch04.drills.chat.ChatActivity
import com.androidaccelerator.p22.ch04.drills.converter.ConverterActivity

class MenuActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val drills = listOf(
            "1. Catalog" to CatalogActivity::class.java, "2. Cart" to CartActivity::class.java,
            "3. Chat" to ChatActivity::class.java, "4. Converter" to ConverterActivity::class.java,
        )
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.safeDrawingPadding().padding(24.dp), Arrangement.spacedBy(8.dp)) {
                        for ((name, activity) in drills) Button({ startActivity(Intent(this@MenuActivity, activity)) }) { Text(name) }
                    }
                }
            }
        }
    }
}
