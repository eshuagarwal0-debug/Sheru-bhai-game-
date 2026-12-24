package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.audio.LuxuryAudioEngine
import com.example.engine.WorldSimulation
import com.example.model.GarageFleet
import com.example.model.PreferencesStore
import com.example.ui.screens.CreditsModal
import com.example.ui.screens.GameScreen
import com.example.ui.screens.SplashAndMenuScreen
import com.example.ui.theme.SheruBhaiTheme

class MainActivity : ComponentActivity() {
    private lateinit var store: PreferencesStore
    private lateinit var sim: WorldSimulation
    private lateinit var audio: LuxuryAudioEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        store = PreferencesStore(applicationContext)
        val initialCars = GarageFleet.cars.map { store.loadCarCustomization(it.id) }
        sim = WorldSimulation(
            initialMansion = store.loadMansion(),
            initialGuards = store.loadBodyguards(),
            initialCars = initialCars,
            initialPreset = store.loadGraphicsPreset(),
            initialTimeMode = store.loadTimeMode()
        )
        audio = LuxuryAudioEngine(sim).apply {
            setMuted(store.loadMuted())
        }

        setContent {
            SheruBhaiTheme {
                var started by remember { mutableStateOf(false) }
                var showCredits by remember { mutableStateOf(false) }

                BackHandler(enabled = showCredits || started) {
                    when {
                        showCredits -> showCredits = false
                        started -> started = false
                    }
                }

                if (!started) {
                    SplashAndMenuScreen(
                        onEnterEmpire = {
                            started = true
                            audio.playLuxuryChime()
                        },
                        onOpenCredits = { showCredits = true }
                    )
                } else {
                    GameScreen(
                        sim = sim,
                        audio = audio,
                        store = store,
                        onOpenCredits = { showCredits = true }
                    )
                }

                if (showCredits) {
                    CreditsModal(onDismiss = { showCredits = false })
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        audio.start()
    }

    override fun onPause() {
        audio.stop()
        super.onPause()
    }
}
