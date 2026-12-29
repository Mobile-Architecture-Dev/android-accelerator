package com.androidaccelerator.p09.ch06.hilt

import android.app.Application
import android.content.Context
import android.os.Bundle
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.Binds
import dagger.Module
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.scopes.ActivityRetainedScoped
import dagger.hilt.android.scopes.ViewModelScoped
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton

@HiltAndroidApp class PlantApp : Application() // 👈 the root of the tree

interface PlantRepository { fun names(): List<String> }
@Singleton class DbPlantRepository @Inject constructor() : PlantRepository { override fun names() = listOf("Fern", "Cactus") }

@Module
@InstallIn(SingletonComponent::class) // 👈 in which component does this rule live?
interface PlantModule { @Binds fun repository(real: DbPlantRepository): PlantRepository }

@ActivityRetainedScoped class Visit @Inject constructor()       // survives a rotation, like a ViewModel
@ViewModelScoped class Undo @Inject constructor()               // one for each ViewModel

@HiltViewModel
class PlantsViewModel @Inject constructor(
    val repository: PlantRepository,
    val saved: SavedStateHandle, // 👈 Hilt gets this one for free
    val undo: Undo,
    val sameUndo: Undo,
    val visit: Visit,
) : ViewModel()

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    val plants: PlantsViewModel by viewModels()
    @Inject lateinit var visit: Visit // 👈 the system builds the activity, so only a field is possible

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState) // 👈 here, the fields are filled
        setContentView(TextView(this).apply { setPadding(48, 96, 48, 48); text = plants.repository.names().joinToString("\n") })
    }
}

/** For places that Hilt can't enter itself: a ContentProvider, a library, a composable. */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface PlantEntryPoint { fun repository(): PlantRepository }

fun Context.plantRepository(): PlantRepository =
    EntryPointAccessors.fromApplication(applicationContext, PlantEntryPoint::class.java).repository()
