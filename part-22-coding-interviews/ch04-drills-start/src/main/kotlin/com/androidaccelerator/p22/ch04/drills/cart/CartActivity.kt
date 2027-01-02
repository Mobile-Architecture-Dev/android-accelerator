package com.androidaccelerator.p22.ch04.drills.cart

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

class CartActivity : ComponentActivity() {
    private val model by viewModels<CartViewModel> {
        viewModelFactory { initializer { CartViewModel(shelf, FakeCouponApi(), createSavedStateHandle()) } } // 👈 our whole DI
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by model.state.collectAsStateWithLifecycle()
            MaterialTheme { Surface { CartScreen(state, model::onAdd, model::onRemove, model::onCode) } }
        }
    }
}
