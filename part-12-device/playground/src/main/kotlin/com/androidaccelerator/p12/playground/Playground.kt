package com.androidaccelerator.p12.playground

import android.Manifest
import android.annotation.SuppressLint
import android.net.ConnectivityManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import com.androidaccelerator.p12.ch01.NearMeButton
import com.androidaccelerator.p12.ch01.Requests
import com.androidaccelerator.p12.ch01.updates
import com.androidaccelerator.p12.ch02.connection
import com.androidaccelerator.p12.ch03.RadioScreen
import com.androidaccelerator.p12.ch03.rememberRadio
import com.androidaccelerator.p12.ch04.CameraScreen
import com.androidaccelerator.p12.ch04.CameraViewModel
import com.androidaccelerator.p12.ch05.canUseGooglePay
import com.androidaccelerator.p12.ch05.motion
import com.androidaccelerator.p12.ch05.stepsToday
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/** A public test stream with several qualities. */
private const val TEST_STREAM = "https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_16x9/bipbop_16x9_variant.m3u8"

class PlaygroundActivity : ComponentActivity() {
    private val lines = mutableStateListOf<String>()
    private var running: Job? = null
    private val askFor = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { log("permissions $it") }

    private fun log(line: String) { Log.i("P12", line); lines.add(0, line) }

    private fun start(name: String, block: suspend () -> Unit) {
        running?.cancel()
        log("start $name")
        running = lifecycleScope.launch { try { block() } catch (e: Exception) { if (e !is CancellationException) log("$name: $e") } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var page by rememberSaveable { mutableStateOf("menu") }
            Column(Modifier.fillMaxSize().safeDrawingPadding()) {
                when (page) {
                    "film" -> Film()
                    "camera" -> CameraScreen(viewModel<CameraViewModel>(), Modifier.height(500.dp))
                    else -> Menu(onOpen = { page = it })
                }
                Column(Modifier.verticalScroll(rememberScrollState())) { lines.take(40).forEach { Text(it) } }
            }
        }
    }

    @SuppressLint("MissingPermission") // The first button asks. Without a yes, the log shows the exception.
    @Composable
    private fun Menu(onOpen: (String) -> Unit) {
        Button({ askFor.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.CAMERA)) }) { Text("Permissions") }
        NearMeButton(onAllowed = { log("button: allowed") }, onDenied = { log("button: denied") })
        val places = remember { LocationServices.getFusedLocationProviderClient(this) }
        Button({ start("map") { places.updates(Requests.map).catch { log("$it") }.collect { log("map ${it.latitude}, ${it.longitude} ±${it.accuracy}") } } }) { Text("Location: map") }
        Button({ start("tour") { places.updates(Requests.tour).catch { log("$it") }.collect { log("tour measured ${it.time / 1000 % 1000} s ${it.latitude}") } } }) { Text("Location: tour") }
        Button({ start("network") { getSystemService(ConnectivityManager::class.java).connection().collect { log("network $it") } } }) { Text("Network") }
        Button({
            start("sensor") {
                var packet = 0; var last = 0L
                motion(maxDelaySeconds = 5)?.collect {
                    val now = System.nanoTime()
                    if (now - last > 500_000_000) { log("sensor packet, $packet values before"); packet = 0 }
                    packet++; last = now
                }
            }
        }) { Text("Sensor in packets") }
        Button({ start("health") { log("steps ${stepsToday()}"); log("google pay ${canUseGooglePay()}") } }) { Text("Steps and pay") }
        Button({ onOpen("film") }) { Text("Film") }
        Button({ onOpen("camera") }) { Text("Camera") }
    }

    @Composable
    private fun Film() {
        val player = rememberRadio() ?: return
        LaunchedEffect(player) {
            player.addListener(object : Player.Listener {
                override fun onVideoSizeChanged(size: VideoSize) = log("film ${size.width}x${size.height} at ${player.currentPosition} ms")
                override fun onPlaybackStateChanged(state: Int) = log("film state $state, buffer ${player.totalBufferedDuration} ms")
            })
            if (player.mediaItemCount == 0) {
                player.setMediaItem(MediaItem.Builder().setUri(TEST_STREAM).setMimeType(MimeTypes.APPLICATION_M3U8).build())
                player.prepare()
                player.play()
            }
        }
        RadioScreen(player)
    }
}
