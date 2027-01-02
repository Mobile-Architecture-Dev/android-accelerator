package com.androidaccelerator.p20.ch01

import android.content.Context
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File

/** Your own model file, for example Gemma. You deliver it, you update it, you pay for the memory. */
class OwnModel(private val context: Context, private val file: File) {

    fun answer(question: String): Flow<String> = flow {
        val config = EngineConfig(
            modelPath = file.path,
            backend = Backend.GPU(),
            cacheDir = context.cacheDir.path, // the second start is faster
        )
        Engine(config).use { engine ->
            engine.initialize() // can take seconds
            engine.createConversation().use { conversation ->
                conversation.sendMessageStream(question).collect { emit(it.toString()) }
            }
        }
    }.flowOn(Dispatchers.IO)
}
