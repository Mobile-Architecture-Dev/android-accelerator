package com.androidaccelerator.p22.ch04.drills.catalog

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

class CatalogActivity : ComponentActivity() {
    private val model by viewModels<CatalogViewModel> {
        viewModelFactory { initializer { CatalogViewModel(FakeCatalogApi(), createSavedStateHandle()) } } // 👈 our whole DI
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by model.state.collectAsStateWithLifecycle()
            MaterialTheme { Surface { CatalogScreen(state, model::onQuery, model::onOnlyInStock, model::onEndReached, model::onRetry) } }
        }
    }
}
