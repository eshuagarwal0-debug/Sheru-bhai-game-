package com.example.ui.screens

import android.opengl.GLSurfaceView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FlightLand
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.audio.LuxuryAudioEngine
import com.example.engine.JetPhase
import com.example.engine.LuxuryWorldRenderer
import com.example.engine.WorldSimulation
import com.example.model.BodyguardConfig
import com.example.model.GraphicsPreset
import com.example.model.HudSnapshot
import com.example.model.MansionConfig
import com.example.model.PlayerMode
import com.example.model.PreferencesStore
import com.example.model.SupercarCustomization
import com.example.model.TimeOfDayMode
import com.example.ui.components.GarageCarCustomizerSheet
import com.example.ui.components.MansionEditorSheet
import com.example.ui.components.MiniMapView
import com.example.ui.components.SettingsAndGuardsSheet
import com.example.ui.components.VehicleSwitchWheel
import com.example.ui.components.VirtualJoystick
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CoastalTeal
import com.example.ui.theme.DeepCardSurface
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.PearlMuted
import com.example.ui.theme.SpaceGroteskFont
import kotlinx.coroutines.delay
import java.util.Locale

private enum class ActiveOverlay {
    NONE, WHEEL, MANSION, GARAGE, SETTINGS
}

@Composable
fun GameScreen(
    sim: WorldSimulation,
    audio: LuxuryAudioEngine,
    store: PreferencesStore,
    onOpenCredits: () -> Unit
) {
    var snapshot by remember { mutableStateOf(sim.buildSnapshot()) }
    var activeOverlay by remember { mutableStateOf(ActiveOverlay.NONE) }
    var mansionCfg by remember { mutableStateOf(sim.mansionConfig) }
    var guardCfg by remember { mutableStateOf(sim.guardConfig) }
    var gfxPreset by remember { mutableStateOf(sim.graphicsPreset) }
    var timeMode by remember { mutableStateOf(sim.timeOfDayMode) }
    var isMuted by remember { mutableStateOf(store.loadMuted()) }
    var editingCarId by remember { mutableIntStateOf(sim.activeCarIndex) }
    var editingCarCustom by remember { mutableStateOf(sim.cars[sim.activeCarIndex].custom) }

    var glViewRef by remember { mutableStateOf<GLSurfaceView?>(null) }

    // Poll lightweight HUD snapshot at ~15Hz (keeps Compose buttery smooth & decoupled from 60Hz GL loop)
    LaunchedEffect(sim) {
        while (true) {
            snapshot = sim.buildSnapshot()
            delay(66L)
        }
    }

    DisposableEffect(glViewRef) {
        onDispose {
            glViewRef?.onPause()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianNavy)) {
        // 1. Live Full-Bleed 3D Open-World OpenGL Surface
        AndroidView(
            factory = { ctx ->
                GLSurfaceView(ctx).apply {
                    setEGLContextClientVersion(2)
                    setEGLConfigChooser(8, 8, 8, 8, 16, 0)
                    preserveEGLContextOnPause = true
                    setRenderer(LuxuryWorldRenderer(sim))
                    renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                    glViewRef = this
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .testTag("world_gl_surface")
        )

        // 2. Invisible Full-Screen Camera Orbit Drag Zone (behind HUD buttons!)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        sim.camYawDeg = (sim.camYawDeg - drag.x * 0.28f) % 360f
                        sim.camPitchDeg = (sim.camPitchDeg + drag.y * 0.20f).coerceIn(8f, 64f)
                    }
                }
        )

        // 3. Minimal Luxury HUD Overlay (safe-area aware!)
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            // Top Bar: Unlimited Balance Badge + Speed/Time + Live Radar Mini-Map
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Unlimited Balance Badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(DeepCardSurface)
                            .border(1.dp, ChampagneGold.copy(alpha = 0.72f), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("unlimited_balance_badge")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(14.dp))
                        Text(
                            text = "∞ \$999,999,999,999+",
                            color = ChampagneGold,
                            fontFamily = SpaceGroteskFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Compact Telemetry Row (Time, FPS, Speed/Alt, Guards)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HudTinyChip(formatHour(snapshot.timeOfDayHour))
                        HudTinyChip("${snapshot.fps} FPS")
                        if (snapshot.mode == PlayerMode.DRIVING_CAR) {
                            HudTinyChip("${snapshot.speedKmh} km/h")
                        } else if (snapshot.mode == PlayerMode.FLYING_HELI || snapshot.mode == PlayerMode.FLYING_JET) {
                            HudTinyChip("ALT ${snapshot.altitudeM}m")
                        }
                    }

                    // Guard Status Pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ObsidianNavy.copy(alpha = 0.65f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = CoastalTeal, modifier = Modifier.size(12.dp))
                        Text(snapshot.guardStatus, color = IvoryWhite.copy(alpha = 0.88f), fontSize = 10.sp)
                    }
                }

                MiniMapView(snapshot = snapshot)
            }

            // Center-top Purchase / Status Toast Banner
            AnimatedVisibility(
                visible = snapshot.purchaseBanner != null && activeOverlay == ActiveOverlay.NONE,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Surface(
                    color = DeepCardSurface,
                    shape = CircleShape,
                    modifier = Modifier.border(1.dp, ChampagneGold.copy(alpha = 0.8f), CircleShape)
                ) {
                    Text(
                        text = snapshot.purchaseBanner.orEmpty(),
                        color = ChampagneGold,
                        fontFamily = SpaceGroteskFont,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            // Bottom Controls Row: Virtual Joystick + Action Controls + Quick Tool Dock
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Left: Smooth Analog Virtual Joystick
                VirtualJoystick(
                    onMove = { x, y, sprint ->
                        sim.moveInputX = x
                        sim.moveInputY = y
                        sim.sprintHeld = sprint
                    }
                )

                // Right: Contextual Interact / Flight / Driving Actions + Minimal Dock
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Contextual Aircraft Controls (Helicopter VTOL or Private Jet Takeoff/Auto-Land)
                    if (snapshot.mode == PlayerMode.FLYING_HELI) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HoldRoundButton(Icons.Rounded.ArrowDownward, "Descend") { held ->
                                sim.throttleInput = if (held) -1f else 0f
                            }
                            HoldRoundButton(Icons.Rounded.ArrowUpward, "Ascend") { held ->
                                sim.throttleInput = if (held) 1f else 0f
                            }
                        }
                    } else if (snapshot.mode == PlayerMode.JET_CABIN || snapshot.mode == PlayerMode.JET_COCKPIT) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PillActionButton("TAKEOFF", Icons.Rounded.FlightTakeoff, ChampagneGold) {
                                sim.triggerJetTakeoff()
                                audio.playLuxuryChime()
                            }
                        }
                    } else if (snapshot.mode == PlayerMode.FLYING_JET) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HoldRoundButton(Icons.Rounded.ArrowDownward, "Pitch Down") { held ->
                                sim.throttleInput = if (held) -1f else 0f
                            }
                            HoldRoundButton(Icons.Rounded.ArrowUpward, "Climb") { held ->
                                sim.throttleInput = if (held) 1f else 0f
                            }
                            if (sim.jetPhase != JetPhase.AUTO_LAND) {
                                PillActionButton("AUTO-LAND", Icons.Rounded.FlightLand, EmeraldAccent) {
                                    sim.triggerJetAutoLand()
                                }
                            }
                        }
                    } else if (snapshot.mode == PlayerMode.DRIVING_CAR) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HudIconChip(Icons.Rounded.Campaign, "Horn", false) { audio.triggerHorn() }
                            HudIconChip(Icons.Rounded.Lightbulb, "Headlights", snapshot.headlightsOn) {
                                sim.toggleHeadlights()
                            }
                        }
                    }

                    // Contextual Interact Button
                    snapshot.interactPrompt?.let { prompt ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(ChampagneGold)
                                .clickable {
                                    sim.handleInteract(prompt.actionType)
                                    audio.playLuxuryChime()
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("interact_button")
                        ) {
                            Icon(Icons.Rounded.ViewInAr, contentDescription = prompt.label, tint = ObsidianNavy, modifier = Modifier.size(18.dp))
                            Column {
                                Text(prompt.label.uppercase(), color = ObsidianNavy, fontFamily = SpaceGroteskFont, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(prompt.subLabel, color = ObsidianNavy.copy(alpha = 0.78f), fontSize = 9.sp)
                            }
                        }
                    }

                    // Minimal Quick-Access Dock (Mansion Editor, Garage Customizer, Switch Wheel, Settings/Guards)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(DeepCardSurface)
                            .border(1.dp, GlassStroke, CircleShape)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        IconButton(
                            onClick = { activeOverlay = ActiveOverlay.MANSION },
                            modifier = Modifier.testTag("mansion_editor_toggle")
                        ) {
                            Icon(Icons.Rounded.Home, contentDescription = "Mansion Editor", tint = ChampagneGold)
                        }
                        IconButton(
                            onClick = {
                                editingCarId = sim.activeCarIndex
                                editingCarCustom = sim.cars[editingCarId].custom
                                activeOverlay = ActiveOverlay.GARAGE
                            },
                            modifier = Modifier.testTag("garage_editor_toggle")
                        ) {
                            Icon(Icons.Rounded.DirectionsCar, contentDescription = "Garage Customizer", tint = IvoryWhite)
                        }
                        IconButton(
                            onClick = { activeOverlay = ActiveOverlay.WHEEL },
                            modifier = Modifier.testTag("vehicle_wheel_toggle")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = "Vehicle Switch Wheel", tint = CoastalTeal)
                        }
                        IconButton(
                            onClick = { activeOverlay = ActiveOverlay.SETTINGS },
                            modifier = Modifier.testTag("settings_toggle")
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = "Graphics & Bodyguards", tint = PearlMuted)
                        }
                    }
                }
            }
        }

        // 4. Interactive Modals & Real-Time Customizers
        when (activeOverlay) {
            ActiveOverlay.WHEEL -> {
                VehicleSwitchWheel(
                    activeMode = snapshot.mode,
                    activeCarIndex = snapshot.activeCarIndex,
                    onSelect = { action, carIdx ->
                        sim.switchToMode(action, carIdx)
                        audio.playLuxuryChime()
                    },
                    onDismiss = { activeOverlay = ActiveOverlay.NONE }
                )
            }
            ActiveOverlay.MANSION -> {
                Box(
                    contentAlignment = Alignment.BottomCenter,
                    modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    MansionEditorSheet(
                        config = mansionCfg,
                        onUpdate = { next, msg ->
                            mansionCfg = next
                            sim.mansionConfig = next
                            store.saveMansion(next)
                            sim.showPurchaseBanner(msg)
                            audio.playLuxuryChime()
                        },
                        onDismiss = { activeOverlay = ActiveOverlay.NONE }
                    )
                }
            }
            ActiveOverlay.GARAGE -> {
                Box(
                    contentAlignment = Alignment.BottomCenter,
                    modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    GarageCarCustomizerSheet(
                        carId = editingCarId,
                        custom = editingCarCustom,
                        onSelectCar = { newId ->
                            editingCarId = newId
                            editingCarCustom = sim.cars[newId].custom
                        },
                        onUpdateCustom = { id, next, msg ->
                            editingCarCustom = next
                            sim.updateCarCustomization(id, next)
                            store.saveCarCustomization(id, next)
                            sim.showPurchaseBanner(msg)
                            audio.playLuxuryChime()
                        },
                        onDriveCar = { id ->
                            sim.switchToMode("CAR", id)
                            audio.playLuxuryChime()
                        },
                        onHornTest = { audio.triggerHorn() },
                        onDismiss = { activeOverlay = ActiveOverlay.NONE }
                    )
                }
            }
            ActiveOverlay.SETTINGS -> {
                SettingsAndGuardsSheet(
                    preset = gfxPreset,
                    timeMode = timeMode,
                    guardConfig = guardCfg,
                    isMuted = isMuted,
                    fps = snapshot.fps,
                    onSetPreset = {
                        gfxPreset = it
                        sim.graphicsPreset = it
                        store.saveGraphicsPreset(it)
                        sim.showPurchaseBanner("Graphics: ${it.label}")
                    },
                    onSetTimeMode = {
                        timeMode = it
                        sim.timeOfDayMode = it
                        store.saveTimeMode(it)
                        sim.showPurchaseBanner("Lighting: ${it.label}")
                    },
                    onSetGuardConfig = {
                        guardCfg = it
                        sim.guardConfig = it
                        store.saveBodyguards(it)
                        audio.playLuxuryChime()
                    },
                    onToggleMute = {
                        isMuted = !isMuted
                        audio.setMuted(isMuted)
                        store.saveMuted(isMuted)
                    },
                    onOpenCredits = onOpenCredits,
                    onDismiss = { activeOverlay = ActiveOverlay.NONE }
                )
            }
            ActiveOverlay.NONE -> {}
        }
    }
}

@Composable
private fun HudTinyChip(text: String) {
    Text(
        text = text,
        color = IvoryWhite,
        fontFamily = SpaceGroteskFont,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(CircleShape)
            .background(ObsidianNavy.copy(alpha = 0.68f))
            .border(1.dp, GlassStroke, CircleShape)
            .padding(horizontal = 9.dp, vertical = 3.dp)
    )
}

@Composable
private fun HudIconChip(icon: androidx.compose.ui.graphics.vector.ImageVector, desc: String, active: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (active) ChampagneGold else DeepCardSurface,
        shape = CircleShape,
        modifier = Modifier
            .border(1.dp, if (active) ChampagneGold else GlassStroke, CircleShape)
    ) {
        IconButton(onClick = onClick) {
            Icon(icon, contentDescription = desc, tint = if (active) ObsidianNavy else IvoryWhite, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun HoldRoundButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onHoldChanged: (Boolean) -> Unit
) {
    Surface(
        color = DeepCardSurface,
        shape = CircleShape,
        modifier = Modifier
            .size(48.dp)
            .border(1.5.dp, ChampagneGold.copy(alpha = 0.7f), CircleShape)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val down = awaitPointerEvent()
                        if (down.changes.any { it.pressed }) {
                            onHoldChanged(true)
                            while (awaitPointerEvent().changes.any { it.pressed }) {}
                            onHoldChanged(false)
                        }
                    }
                }
            }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = label, tint = ChampagneGold, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun PillActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(CircleShape)
            .background(color)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("action_${label.lowercase()}")
    ) {
        Icon(icon, contentDescription = label, tint = ObsidianNavy, modifier = Modifier.size(18.dp))
        Text(label, color = ObsidianNavy, fontFamily = SpaceGroteskFont, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

private fun formatHour(hour: Float): String {
    val h = ((hour.toInt() % 24) + 24) % 24
    val m = ((hour - hour.toInt()) * 60f).toInt().coerceIn(0, 59)
    return String.format(Locale.US, "%02d:%02d", h, m)
}
