package com.androidaccelerator.p04.ch02.steps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class OrderActivity : ComponentActivity() {
    val model: OrderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { OrderScreen(model) }
    }
}

@Composable
fun OrderScreen(model: OrderViewModel) {
    val step by model.step.collectAsStateWithLifecycle()
    BackHandler(enabled = step == Step.ADDRESS || step == Step.GIFT) { model.back() }
    Column(Modifier.safeDrawingPadding().padding(16.dp)) {
        Text("Step ${step.ordinal + 1}: $step")
        when (step) {
            Step.NAME -> Field("Your name", model.name.collectAsStateWithLifecycle().value, model::setName)
            Step.ADDRESS -> Field("Address", model.address.collectAsStateWithLifecycle().value, model::setAddress)
            Step.GIFT -> { Field("Gift message", model.message.collectAsStateWithLifecycle().value, model::setMessage); GiftPaper() }
            Step.DONE -> Text("Thank you, ${model.name.collectAsStateWithLifecycle().value}!")
        }
        if (step != Step.DONE) Button(onClick = model::next) { Text(if (step == Step.GIFT) "Order now" else "Next") }
    }
}

@Composable
private fun Field(label: String, value: String, onChange: (String) -> Unit) =
    OutlinedTextField(value, onChange, label = { Text(label) })

@Composable
private fun GiftPaper() {
    // TODO Part D: which gift paper is open? This is only for the screen, but it should survive as well.
    var paper by remember { mutableStateOf("stars") }
    listOf("stars", "stripes", "cats").forEach { TextButton(onClick = { paper = it }) { Text(if (it == paper) "[$it]" else it) } }
}
