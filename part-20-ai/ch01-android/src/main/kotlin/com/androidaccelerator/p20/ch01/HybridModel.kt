package com.androidaccelerator.p20.ch01

import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.InferenceMode
import com.google.firebase.ai.OnDeviceConfig
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.PublicPreviewAPI

/** First the phone, then the cloud. Needs a Firebase project, and App Check in front of it. */
@OptIn(PublicPreviewAPI::class)
fun hybridModel(cloudModel: String): GenerativeModel =
    Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
        modelName = cloudModel, // from Remote Config, because models are switched off
        onDeviceConfig = OnDeviceConfig(mode = InferenceMode.PREFER_ON_DEVICE),
    )

data class Answer(val text: String, val from: String)

@OptIn(PublicPreviewAPI::class)
suspend fun GenerativeModel.ask(prompt: String): Answer {
    val response = generateContent(prompt)
    return Answer(response.text.orEmpty(), from = response.inferenceSource.toString())
}
