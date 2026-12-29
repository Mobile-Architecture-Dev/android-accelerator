package com.androidaccelerator.p06.ch10

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.AbstractComposeView
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.viewinterop.AndroidView

/** A view in Compose: factory once, update for each new state. */
@Composable
fun Rating(stars: Int, onRate: (Int) -> Unit, modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context -> StarsView(context) },
        modifier = modifier,
        update = { view ->
            view.stars = stars
            view.onRate = onRate
        },
    )
}

/** Compose in a view. For the XML layouts, it's a view like any other. */
class GreetingView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : AbstractComposeView(context, attrs) {
    var name by mutableStateOf("")

    init { setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed) }

    @Composable override fun Content() = Text("Hello $name")
}

fun FrameLayout.addCompose(strategy: ViewCompositionStrategy, content: @Composable () -> Unit) =
    ComposeView(context).also {
        it.setViewCompositionStrategy(strategy)
        it.setContent(content)
        addView(it)
    }
