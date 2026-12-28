package com.androidaccelerator.p02.ch05.collect

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CollectTest {
    private val main = shadowOf(Looper.getMainLooper())
    private fun pass(millis: Long) = main.idleFor(Duration.ofMillis(millis))

    private var starts = 0
    private var active = 0
    private val gps = flow {
        starts++
        active++
        try {
            var place = 0
            while (true) { emit(++place); delay(1_000) }
        } finally {
            active--
        }
    }
    private val shown = mutableListOf<Int>()

    /** Returns: is the GPS active in the background, how many values were shown there, how many starts after the return. */
    private fun run(start: AppCompatActivity.() -> Unit): Triple<Int, Int, Int> {
        val controller = Robolectric.buildActivity(PlainActivity::class.java).setup()
        controller.get().start()
        pass(2_500)
        controller.pause().stop()
        val before = shown.size
        pass(5_000)
        val background = active to shown.size - before
        controller.start().resume()
        pass(500)
        val result = Triple(background.first, background.second, starts)
        controller.pause().stop().destroy()
        pass(10)
        assertEquals(0, active)
        return result
    }

    @Test fun `lifecycleScope alone works on in the background`() =
        assertEquals(Triple(1, 5, 1), run { showAlways(gps) { shown += it } })

    @Test fun `launchWhenStarted shows nothing, but the GPS stays on`() =
        assertEquals(Triple(1, 0, 1), run { showPaused(gps) { shown += it } })

    @Test fun `repeatOnLifecycle stops the GPS and starts it again`() =
        assertEquals(Triple(0, 0, 2), run { showWhileVisible(gps) { shown += it } })

    @Test fun `WhileSubscribed survives a rotation, repeatOnLifecycle alone doesn't`() {
        val controller = Robolectric.buildActivity(ModelActivity::class.java).setup()
        ModelActivity.gps = gps
        controller.get().bind()
        pass(1_500)
        assertEquals(1, starts)
        controller.recreate()
        controller.get().bind()
        pass(1_500)
        assertEquals(1, starts)
        controller.pause().stop()
        pass(4_900)
        assertEquals(1, active)
        pass(200)
        assertEquals(0, active)
    }

    @Test fun `collectAsStateWithLifecycle leaves in the background`() {
        val places = MutableStateFlow(1)
        val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        controller.get().setContent { PlaceScreen(places) }
        pass(100)
        assertEquals(1, places.subscriptionCount.value)
        controller.pause().stop()
        pass(100)
        assertEquals(0, places.subscriptionCount.value)
        controller.start().resume()
        pass(100)
        assertEquals(1, places.subscriptionCount.value)
    }
}

class PlainActivity : AppCompatActivity() {
    override fun onCreate(state: android.os.Bundle?) {
        setTheme(androidx.appcompat.R.style.Theme_AppCompat)
        super.onCreate(state)
    }
}

class ModelActivity : AppCompatActivity() {
    override fun onCreate(state: android.os.Bundle?) {
        setTheme(androidx.appcompat.R.style.Theme_AppCompat)
        super.onCreate(state)
    }

    fun bind() {
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = PlaceViewModel(gps) as T
        }
        val model = ViewModelProvider(this, factory)[PlaceViewModel::class.java]
        showWhileVisible(model.place) { }
    }

    companion object {
        lateinit var gps: kotlinx.coroutines.flow.Flow<Int>
    }
}
