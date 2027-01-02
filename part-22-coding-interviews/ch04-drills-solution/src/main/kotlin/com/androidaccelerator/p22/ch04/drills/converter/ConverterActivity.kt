package com.androidaccelerator.p22.ch04.drills.converter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

class ConverterActivity : ComponentActivity() {
    private val model by viewModels<ConverterViewModel> {
        viewModelFactory { initializer { ConverterViewModel(FakeRatesApi(), createSavedStateHandle()) } } // 👈 our whole DI
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by model.state.collectAsStateWithLifecycle()
            MaterialTheme { Surface { ConverterScreen(state, model::onAmount, model::onSelect) } }
        }
    }
}
