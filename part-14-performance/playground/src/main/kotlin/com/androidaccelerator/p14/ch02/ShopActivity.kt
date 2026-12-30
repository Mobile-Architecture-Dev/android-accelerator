package com.androidaccelerator.p14.ch02

import android.os.Bundle
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.ReportDrawnWhen
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch

class ShopActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val menu = (application as ShopApp).menu
        setContent { MaterialTheme { Shop(menu) } }
        if (startMode() != StartMode.SLOW) whenIdle { lifecycleScope.launch(Dispatchers.Default) { AdsSdk.start() } }
    }
}

/** Runs once, as soon as the main thread has nothing better to do. */
fun whenIdle(work: () -> Unit) = Looper.myQueue().addIdleHandler { work(); false }

@OptIn(ExperimentalCoroutinesApi::class)
@Composable
fun Shop(menu: Deferred<List<Dish>>) {
    val dishes by produceState(if (menu.isCompleted) menu.getCompleted() else null) { value = menu.await() }
    ReportDrawnWhen { dishes != null } // 👈 "fully drawn" means: the menu is there
    Column(Modifier.padding(24.dp)) {
        Text("The Fast Bakery", style = MaterialTheme.typography.headlineMedium)
        when (val all = dishes) {
            null -> Text("One moment...")
            else -> LazyColumn { items(all) { Text("${it.name}  ${it.cents} ct", Modifier.padding(8.dp)) } }
        }
    }
}
