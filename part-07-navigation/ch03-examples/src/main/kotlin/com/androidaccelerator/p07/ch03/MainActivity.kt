package com.androidaccelerator.p07.ch03

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import androidx.navigation3.runtime.deeplink.invoke
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

class MainActivity : ComponentActivity() {
    private val links = Channel<Intent>(Channel.UNLIMITED)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // After a rotation, the old intent is still there. But the link has been opened already.
        if (savedInstanceState == null) links.trySend(intent)
        setContent { MaterialTheme { LinkApp(links.receiveAsFlow()) } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        links.trySend(intent)
    }
}

@Composable
fun LinkApp(links: Flow<Intent>) {
    val backStack = rememberNavBackStack(HomeKey)
    LaunchedEffect(links) {
        links.collect { intent ->
            val target = backStackFor(DeepLinkRequest(intent)) ?: return@collect
            backStack.clear()
            backStack.addAll(target)
        }
    }
    NavDisplay(
        backStack = backStack,
        modifier = Modifier.safeDrawingPadding(),
        entryProvider = entryProvider {
            entry<HomeKey> { Text("Home") }
            entry<PizzaKey> { Text("Pizza ${it.id}, coupon: ${it.coupon}") }
            entry<OrderKey> { Text("Order ${it.id}") }
        },
    )
}
