package com.androidaccelerator.p11.ch05

import android.content.Context
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.Button
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.Text
import java.time.LocalDate

class PlantWidget : GlanceAppWidget() {
    /** This runs in our process. The launcher only gets the result. */
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        // Slow loading belongs here, before provideContent.
        provideContent {
            // Listen, do not read once: a session that is still open draws again by itself.
            val plants by Plants.all.collectAsState()
            GlanceTheme { Content(plants.values.filter { it.isThirsty(LocalDate.now()) }) }
        }
    }

    /** The picture in the widget picker, on Android 15 and later. */
    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        val example = listOf(Plant("fern", "Fern", 3, LocalDate.of(2026, 1, 1)))
        provideContent { GlanceTheme { Content(example) } }
    }

    @Composable
    private fun Content(thirsty: List<Plant>) {
        Column(GlanceModifier.fillMaxSize().background(GlanceTheme.colors.widgetBackground).padding(12.dp)) {
            if (thirsty.isEmpty()) Text("Everybody is happy")
            thirsty.take(3).forEach { plant ->
                Button(
                    text = "Water ${plant.name}",
                    onClick = actionRunCallback<WaterAction>(actionParametersOf(WaterAction.PLANT to plant.id)),
                )
            }
        }
    }
}

class PlantWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = PlantWidget()
}

class WaterAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        Plants.water(parameters[PLANT] ?: return, LocalDate.now())
        PlantWidget().updateAll(context)
    }

    companion object {
        val PLANT = ActionParameters.Key<String>("plant")
    }
}

/** Call it once after an update of the app. The system allows about two calls an hour. */
suspend fun publishPreview(context: Context) {
    if (Build.VERSION.SDK_INT < 35) return // older versions show previewImage from the XML
    GlanceAppWidgetManager(context).setWidgetPreviews(PlantWidgetReceiver::class)
}
