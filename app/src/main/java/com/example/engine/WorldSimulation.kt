package com.example.engine

import com.example.model.BodyguardConfig
import com.example.model.GarageFleet
import com.example.model.GraphicsPreset
import com.example.model.HudSnapshot
import com.example.model.InteractAction
import com.example.model.InteractPrompt
import com.example.model.MansionConfig
import com.example.model.MarkerType
import com.example.model.MiniMapMarker
import com.example.model.PlayerMode
import com.example.model.SupercarCustomization
import com.example.model.TimeOfDayMode
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class WorldCarState(
    val id: Int,
    var x: Float,
    var y: Float,
    var z: Float,
    var yawDeg: Float,
    var speed: Float = 0f,
    var steerDeg: Float = 0f,
    var wheelSpinDeg: Float = 0f,
    var bodyPitchDeg: Float = 0f,
    var bodyRollDeg: Float = 0f,
    var custom: SupercarCustomization
)

class BodyguardState(
    val index: Int,
    var x: Float,
    var y: Float,
    var z: Float,
    var yawDeg: Float = 0f,
    var speedRatio: Float = 0f,
    var walkPhase: Float = 0f,
    var isSaluting: Boolean = false,
    var saluteTimer: Float = 0f,
    var hiddenInVehicle: Boolean = false
)

enum class JetPhase(val label: String) {
    PARKED("Parked at Apron"),
    TAXI_TAKEOFF("Runway Takeoff"),
    CRUISE("High-Altitude Flight"),
    AUTO_LAND("Auto-Landing Approach")
}

class WorldSimulation(
    initialMansion: MansionConfig,
    initialGuards: BodyguardConfig,
    initialCars: List<SupercarCustomization>,
    initialPreset: GraphicsPreset,
    initialTimeMode: TimeOfDayMode
) {
    @Volatile var mansionConfig: MansionConfig = initialMansion
    @Volatile var guardConfig: BodyguardConfig = initialGuards
    @Volatile var graphicsPreset: GraphicsPreset = initialPreset
    @Volatile var timeOfDayMode: TimeOfDayMode = initialTimeMode
    @Volatile var timeOfDayHour: Float = initialTimeMode.fixedHour ?: 17.6f

    // Player inputs (written safely from Compose touch thread)
    @Volatile var moveInputX: Float = 0f
    @Volatile var moveInputY: Float = 0f // +1 forward
    @Volatile var throttleInput: Float = 0f // for flight up/down (-1..+1)
    @Volatile var sprintHeld: Boolean = false
    @Volatile var hornPressed: Boolean = false

    // Camera orbit angles (drag zone updates these)
    @Volatile var camYawDeg: Float = 180f
    @Volatile var camPitchDeg: Float = 18f
    @Volatile var camDistance: Float = 11f

    // World Entity Coordinates
    var mode: PlayerMode = PlayerMode.ON_FOOT
    var playerX = 0f
    var playerY = 0f
    var playerZ = 10.5f
    var playerYawDeg = 0f
    var playerSpeed = 0f
    var walkPhase = 0f

    // Glass Elevator animation
    var elevatorY = 0f
    private var elevatorTargetY = 0f
    private var elevatorRiding = false

    // Active Vehicle
    var activeCarIndex = 0
    val cars: List<WorldCarState> = GarageFleet.cars.mapIndexed { idx, spec ->
        val row = idx / 5
        val col = idx % 5
        val startX = -24f + col * 12f
        val startZ = if (row == 0) 20.5f else 26.2f
        WorldCarState(
            id = idx,
            x = startX,
            y = 0f,
            z = startZ,
            yawDeg = if (row == 0) 15f else -15f,
            custom = initialCars.getOrElse(idx) {
                SupercarCustomization(spec.defaultPaintIndex, spec.defaultRimIndex, spec.defaultSpoilerIndex, spec.defaultInteriorIndex, true)
            }
        )
    }

    // Personal Twin-Engine Helicopter (starts on Mansion Rooftop H-marked Helipad)
    var heliX = -3f
    var heliY = HELIPAD_Y
    var heliZ = -6f
    var heliYawDeg = 25f
    var heliPitchDeg = 0f
    var heliRollDeg = 0f
    var heliVelX = 0f
    var heliVelY = 0f
    var heliVelZ = 0f
    var heliRotorRpm = 0f // 0..1
    var heliRotorAngle = 0f

    // Long-Range Private Jet ("Sheru Air One") at Gated Private Airport Apron
    var jetX = JET_APRON_X
    var jetY = 0f
    var jetZ = JET_APRON_Z
    var jetYawDeg = 180f // pointing North toward -Z runway when aligned
    var jetPitchDeg = 0f
    var jetRollDeg = 0f
    var jetSpeed = 0f
    var jetPhase: JetPhase = JetPhase.PARKED
    var jetCabinWalkZ = 0f
    private var jetPhaseTimer = 0f

    // Two loyal AI Bodyguards
    val bodyguards = listOf(
        BodyguardState(0, -2.1f, 0f, 9.6f),
        BodyguardState(1, 2.1f, 0f, 9.6f)
    )

    // Smooth purchase banner notification
    @Volatile private var purchaseBannerText: String? = null
    @Volatile private var purchaseBannerTimer = 0f

    // FPS tracking
    var fps = 60
    private var fpsAccum = 0f
    private var fpsFrames = 0

    // Audio telemetry
    @Volatile var audioCarRpm = 0f
    @Volatile var audioCarActive = false
    @Volatile var audioHeliRpm = 0f
    @Volatile var audioJetThrust = 0f

    // Cached static landmarks for minimap
    private val staticMarkers = listOf(
        MiniMapMarker("Mansion", 0f, -6f, MarkerType.MANSION),
        MiniMapMarker("Garage", 0f, 23f, MarkerType.GARAGE),
        MiniMapMarker("Helipad", -3f, -6f, MarkerType.HELIPAD),
        MiniMapMarker("Airport", 32f, -218f, MarkerType.AIRPORT),
        MiniMapMarker("Runway", 18f, -285f, MarkerType.RUNWAY)
    )

    fun showPurchaseBanner(msg: String) {
        purchaseBannerText = msg
        purchaseBannerTimer = 2.6f
    }

    fun updateCarCustomization(carId: Int, custom: SupercarCustomization) {
        cars.getOrNull(carId)?.custom = custom
    }

    fun toggleHeadlights() {
        val car = cars.getOrNull(activeCarIndex) ?: return
        car.custom = car.custom.copy(headlightsOn = !car.custom.headlightsOn)
    }

    fun step(rawDt: Float) {
        val dt = rawDt.coerceIn(0.001f, 0.05f)

        // FPS counter
        fpsAccum += dt
        fpsFrames++
        if (fpsAccum >= 0.5f) {
            fps = (fpsFrames / fpsAccum).toInt().coerceIn(1, 120)
            fpsAccum = 0f
            fpsFrames = 0
        }

        // Day-Night lighting clock
        val fixed = timeOfDayMode.fixedHour
        if (fixed != null) {
            timeOfDayHour = Math3D.smoothDamp(timeOfDayHour, fixed, 2.2f, dt)
        } else {
            timeOfDayHour = (timeOfDayHour + dt * 0.25f) % 24f
        }

        if (purchaseBannerTimer > 0f) {
            purchaseBannerTimer -= dt
            if (purchaseBannerTimer <= 0f) purchaseBannerText = null
        }

        // Animate glass elevator ride
        if (elevatorRiding) {
            elevatorY = Math3D.smoothDamp(elevatorY, elevatorTargetY, 2.8f, dt)
            playerX = ELEVATOR_X
            playerZ = ELEVATOR_Z
            playerY = elevatorY
            if (abs(elevatorY - elevatorTargetY) < 0.08f) {
                elevatorY = elevatorTargetY
                playerY = elevatorTargetY
                elevatorRiding = false
                // Step cleanly onto landing deck
                if (elevatorTargetY > 5f) {
                    playerX = 11.2f
                    playerZ = -6f
                } else {
                    playerX = 13.5f
                    playerZ = -1.5f
                }
            }
        }

        when (mode) {
            PlayerMode.ON_FOOT -> if (!elevatorRiding) updateOnFoot(dt)
            PlayerMode.DRIVING_CAR -> updateDriving(dt)
            PlayerMode.FLYING_HELI -> updateHelicopter(dt)
            PlayerMode.JET_CABIN, PlayerMode.JET_COCKPIT, PlayerMode.FLYING_JET -> updatePrivateJet(dt)
        }

        // Idle rotor spin-down when not flying heli
        if (mode != PlayerMode.FLYING_HELI) {
            heliRotorRpm = Math3D.smoothDamp(heliRotorRpm, 0f, 0.7f, dt)
        }
        heliRotorAngle = (heliRotorAngle + heliRotorRpm * 1150f * dt) % 360f

        updateBodyguards(dt)

        // Update audio synthesizer parameters
        audioCarActive = mode == PlayerMode.DRIVING_CAR
        audioCarRpm = if (audioCarActive) {
            val c = cars[activeCarIndex]
            val spec = GarageFleet.cars[activeCarIndex]
            (abs(c.speed) / spec.maxSpeed).coerceIn(0f, 1f)
        } else 0f
        audioHeliRpm = heliRotorRpm
        audioJetThrust = when (jetPhase) {
            JetPhase.PARKED -> 0f
            JetPhase.TAXI_TAKEOFF -> 0.85f
            JetPhase.CRUISE -> 0.65f
            JetPhase.AUTO_LAND -> 0.42f
        }
    }

    private fun updateOnFoot(dt: Float) {
        val ix = moveInputX
        val iy = moveInputY
        val mag = sqrt(ix * ix + iy * iy).coerceAtMost(1f)
        val maxWalkSpeed = if (sprintHeld || mag > 0.92f) 11.5f else 6.4f

        if (mag > 0.08f) {
            // Camera-relative movement direction
            val camRad = camYawDeg * Math3D.DEG_TO_RAD
            val forwardX = -sin(camRad)
            val forwardZ = -cos(camRad)
            val rightX = cos(camRad)
            val rightZ = -sin(camRad)

            val wx = forwardX * iy + rightX * ix
            val wz = forwardZ * iy + rightZ * ix
            val targetYaw = Math3D.atan2Deg(wx, wz)
            playerYawDeg = Math3D.lerpAngleDeg(playerYawDeg, targetYaw, dt * 10f)
            playerSpeed = Math3D.smoothDamp(playerSpeed, mag * maxWalkSpeed, 8f, dt)

            val nx = playerX + Math3D.forwardX(playerYawDeg) * playerSpeed * dt
            val nz = playerZ + Math3D.forwardZ(playerYawDeg) * playerSpeed * dt
            val clamped = clampWalkablePosition(nx, nz)
            playerX = clamped.first
            playerZ = clamped.second
            walkPhase += dt * (if (sprintHeld) 13f else 8.5f) * mag
        } else {
            playerSpeed = Math3D.smoothDamp(playerSpeed, 0f, 10f, dt)
        }

        // Exterior Grand Staircase seamlessly connecting Ground (y=0) to Rooftop Helipad (y=10.4)
        playerY = computeGroundOrStairHeight(playerX, playerZ, playerY)
    }

    private fun clampWalkablePosition(nx: Float, nz: Float): Pair<Float, Float> {
        // Keep away from deep ocean west of beach
        var x = nx.coerceIn(-48f, 185f)
        var z = nz.coerceIn(-360f, 130f)
        // Avoid walking straight into the infinity pool water center unless already near edge
        if (playerY < 1.5f && x in -33.5f..-19.5f && z in -11.5f..9.5f) {
            x = -19.2f
        }
        return Pair(x, z)
    }

    private fun computeGroundOrStairHeight(x: Float, z: Float, currentY: Float): Float {
        // Staircase region along east side of mansion x: 12.2..16.2, z: -13..3
        if (x in 12.2f..16.2f && z in -13.5f..3.5f) {
            val t = ((3.0f - z) / 16.0f).coerceIn(0f, 1f)
            return t * HELIPAD_DECK_Y
        }
        // Rooftop helipad & sky lounge deck
        if (currentY > 6.5f && x in -18.5f..16.5f && z in -16.5f..4.5f) {
            return HELIPAD_DECK_Y
        }
        return 0f
    }

    private fun updateDriving(dt: Float) {
        val car = cars[activeCarIndex]
        val spec = GarageFleet.cars[activeCarIndex]
        val throttle = moveInputY
        val steerInput = moveInputX

        val targetSpeed = when {
            throttle > 0.05f -> throttle * spec.maxSpeed
            throttle < -0.05f -> throttle * spec.maxSpeed * 0.42f
            else -> 0f
        }
        val accelRate = if (abs(targetSpeed) > abs(car.speed)) spec.acceleration else 19f
        val delta = targetSpeed - car.speed
        car.speed += delta.coerceIn(-accelRate * dt, accelRate * dt)

        // Arcade steering with drift feel for Drift Coupe
        val speedFactor = (abs(car.speed) / 8f).coerceIn(0f, 1f)
        val dirSign = if (car.speed >= -0.2f) 1f else -1f
        car.steerDeg = Math3D.smoothDamp(car.steerDeg, -steerInput * 28f, 10f, dt)
        val turnRate = -steerInput * spec.handling * 46f * speedFactor * dirSign
        car.yawDeg = (car.yawDeg + turnRate * dt) % 360f

        val nx = car.x + Math3D.forwardX(car.yawDeg) * car.speed * dt
        val nz = car.z + Math3D.forwardZ(car.yawDeg) * car.speed * dt

        // Keep out of ocean & skyscraper centers cleanly
        car.x = nx.coerceIn(-42f, 175f)
        car.z = nz.coerceIn(-350f, 130f)
        car.y = 0f

        // Suspension pitch & roll for juicy driving feedback
        val targetRoll = steerInput * speedFactor * (if (spec.id == 6) 4.2f else 2.8f)
        val targetPitch = if (throttle > 0.1f) -1.8f else if (throttle < -0.1f) 1.6f else 0f
        car.bodyRollDeg = Math3D.smoothDamp(car.bodyRollDeg, targetRoll, 8f, dt)
        car.bodyPitchDeg = Math3D.smoothDamp(car.bodyPitchDeg, targetPitch, 8f, dt)
        car.wheelSpinDeg = (car.wheelSpinDeg + car.speed * 130f * dt) % 360f

        // Sync player to driver seat & subtly align camera behind car
        playerX = car.x
        playerY = car.y
        playerZ = car.z
        playerYawDeg = car.yawDeg
        playerSpeed = abs(car.speed)
        if (abs(car.speed) > 1.5f) {
            camYawDeg = Math3D.lerpAngleDeg(camYawDeg, car.yawDeg + 180f, dt * 1.6f)
        }
    }

    private fun updateHelicopter(dt: Float) {
        // Spin up rotor smoothly before lift
        heliRotorRpm = Math3D.smoothDamp(heliRotorRpm, 1.0f, 1.3f, dt)
        val liftReady = heliRotorRpm > 0.45f

        val yawInput = -moveInputX
        val fwdInput = moveInputY
        val altInput = throttleInput

        heliYawDeg = (heliYawDeg + yawInput * 65f * dt) % 360f

        if (liftReady) {
            val targetVy = altInput * 13.5f
            heliVelY = Math3D.smoothDamp(heliVelY, targetVy, 3.2f, dt)
            val fwdSpeed = fwdInput * 28f
            val tx = Math3D.forwardX(heliYawDeg) * fwdSpeed
            val tz = Math3D.forwardZ(heliYawDeg) * fwdSpeed
            heliVelX = Math3D.smoothDamp(heliVelX, tx, 2.5f, dt)
            heliVelZ = Math3D.smoothDamp(heliVelZ, tz, 2.5f, dt)
        } else {
            heliVelX = 0f; heliVelY = 0f; heliVelZ = 0f
        }

        heliX = (heliX + heliVelX * dt).coerceIn(-120f, 220f)
        heliZ = (heliZ + heliVelZ * dt).coerceIn(-390f, 180f)
        heliY += heliVelY * dt

        // Minimum floor height (rooftop helipad vs ground vs airport helipad)
        val overRooftop = heliX in -17f..12f && heliZ in -16f..4f
        val minY = if (overRooftop) HELIPAD_Y else 0f
        if (heliY < minY) {
            heliY = minY
            heliVelY = 0f
        }
        if (heliY > 110f) heliY = 110f

        // Smooth pitch/roll tilt physics
        val airborne = heliY > minY + 0.5f
        val targetPitch = if (airborne) fwdInput * 14f else 0f
        val targetRoll = if (airborne) -yawInput * 16f else 0f
        heliPitchDeg = Math3D.smoothDamp(heliPitchDeg, targetPitch, 5f, dt)
        heliRollDeg = Math3D.smoothDamp(heliRollDeg, targetRoll, 5f, dt)

        playerX = heliX
        playerY = heliY
        playerZ = heliZ
        playerYawDeg = heliYawDeg
        playerSpeed = sqrt(heliVelX * heliVelX + heliVelZ * heliVelZ)
        camYawDeg = Math3D.lerpAngleDeg(camYawDeg, heliYawDeg + 180f, dt * 1.4f)
    }

    private fun updatePrivateJet(dt: Float) {
        when (jetPhase) {
            JetPhase.PARKED -> {
                jetSpeed = 0f
                jetPitchDeg = Math3D.smoothDamp(jetPitchDeg, 0f, 4f, dt)
                jetRollDeg = Math3D.smoothDamp(jetRollDeg, 0f, 4f, dt)
                if (mode == PlayerMode.JET_CABIN) {
                    jetCabinWalkZ = (jetCabinWalkZ + moveInputY * 4.5f * dt).coerceIn(-4.2f, 4.8f)
                }
            }
            JetPhase.TAXI_TAKEOFF -> {
                jetPhaseTimer += dt
                // Smoothly align on runway centerline and accelerate North (-Z)
                jetX = Math3D.smoothDamp(jetX, RUNWAY_X, 2.2f, dt)
                jetYawDeg = Math3D.lerpAngleDeg(jetYawDeg, 180f, dt * 3.0f)
                jetSpeed = Math3D.smoothDamp(jetSpeed, 62f, 0.85f, dt)
                jetZ -= jetSpeed * dt
                if (jetSpeed > 32f) {
                    val climbT = ((jetSpeed - 32f) / 30f).coerceIn(0f, 1f)
                    jetPitchDeg = Math3D.smoothDamp(jetPitchDeg, -14f * climbT, 2.5f, dt)
                    jetY += (18f * climbT) * dt
                }
                if (jetY >= 46f) {
                    jetPhase = JetPhase.CRUISE
                    mode = PlayerMode.FLYING_JET
                    showPurchaseBanner("Airborne • High-Altitude Cruise")
                }
            }
            JetPhase.CRUISE -> {
                val turn = -moveInputX
                val pitchCtrl = throttleInput
                jetYawDeg = (jetYawDeg + turn * 32f * dt) % 360f
                jetSpeed = (jetSpeed + moveInputY * 18f * dt).coerceIn(36f, 88f)
                jetX += Math3D.forwardX(jetYawDeg) * jetSpeed * dt
                jetZ += Math3D.forwardZ(jetYawDeg) * jetSpeed * dt
                jetY = (jetY + pitchCtrl * 16f * dt).coerceIn(22f, 160f)
                jetPitchDeg = Math3D.smoothDamp(jetPitchDeg, -pitchCtrl * 12f, 3f, dt)
                jetRollDeg = Math3D.smoothDamp(jetRollDeg, -turn * 24f, 3.2f, dt)

                // Soft coastal airspace wrap if straying super far
                if (Math3D.lengthXZ(jetX, jetZ + 120f) > 420f) {
                    val backYaw = Math3D.atan2Deg(-jetX, -120f - jetZ)
                    jetYawDeg = Math3D.lerpAngleDeg(jetYawDeg, backYaw, dt * 1.4f)
                }
                camYawDeg = Math3D.lerpAngleDeg(camYawDeg, jetYawDeg + 180f, dt * 1.8f)
            }
            JetPhase.AUTO_LAND -> {
                // Smoothly guide private jet onto final approach back to apron
                val dx = JET_APRON_X - jetX
                val dz = JET_APRON_Z - jetZ
                val dist = sqrt(dx * dx + dz * dz)
                val targetYaw = Math3D.atan2Deg(dx, dz)
                jetYawDeg = Math3D.lerpAngleDeg(jetYawDeg, targetYaw, dt * 2.4f)
                jetSpeed = Math3D.smoothDamp(jetSpeed, if (dist > 35f) 42f else 12f, 1.4f, dt)
                jetX += Math3D.forwardX(jetYawDeg) * jetSpeed * dt
                jetZ += Math3D.forwardZ(jetYawDeg) * jetSpeed * dt
                val targetY = ((dist - 12f) * 0.22f).coerceIn(0f, 55f)
                jetY = Math3D.smoothDamp(jetY, targetY, 2.0f, dt)
                jetPitchDeg = Math3D.smoothDamp(jetPitchDeg, if (jetY > 1f) 5f else 0f, 3f, dt)
                jetRollDeg = Math3D.smoothDamp(jetRollDeg, 0f, 3.5f, dt)

                if (dist < 4.5f && jetY < 1.0f) {
                    jetX = JET_APRON_X
                    jetZ = JET_APRON_Z
                    jetY = 0f
                    jetYawDeg = 180f
                    jetSpeed = 0f
                    jetPitchDeg = 0f
                    jetRollDeg = 0f
                    jetPhase = JetPhase.PARKED
                    mode = PlayerMode.JET_CABIN
                    showPurchaseBanner("Touchdown • Parked at Private Apron")
                }
            }
        }
        playerX = jetX
        playerY = jetY
        playerZ = jetZ
        playerYawDeg = jetYawDeg
        playerSpeed = jetSpeed
    }

    private fun updateBodyguards(dt: Float) {
        val spacing = guardConfig.formationTightness.coerceIn(0.75f, 1.5f)
        val inSuvOrGt = mode == PlayerMode.DRIVING_CAR && GarageFleet.cars[activeCarIndex].seatsAllGuards
        val inHeli = mode == PlayerMode.FLYING_HELI
        val inJet = mode == PlayerMode.JET_CABIN || mode == PlayerMode.JET_COCKPIT || mode == PlayerMode.FLYING_JET

        for (g in bodyguards) {
            val side = if (g.index == 0) -1f else 1f
            if (inSuvOrGt || (inHeli && heliY > 2f) || (inJet && jetY > 2f)) {
                g.hiddenInVehicle = true
                g.x = playerX
                g.y = playerY
                g.z = playerZ
                continue
            }
            g.hiddenInVehicle = false

            // Flanking formation around Sheru Bhai (or standing guard beside parked car/aircraft!)
            val anchorX: Float
            val anchorZ: Float
            val anchorY: Float
            val anchorYaw: Float
            if (mode == PlayerMode.DRIVING_CAR) {
                // Waiting attentively near mansion/car doorway until stopping
                val car = cars[activeCarIndex]
                anchorX = car.x; anchorZ = car.z; anchorY = 0f; anchorYaw = car.yawDeg
            } else if (mode == PlayerMode.FLYING_HELI) {
                anchorX = heliX; anchorZ = heliZ; anchorY = heliY; anchorYaw = heliYawDeg
            } else if (inJet) {
                anchorX = jetX - 5.5f; anchorZ = jetZ + 5.2f; anchorY = 0f; anchorYaw = 90f
            } else {
                anchorX = playerX; anchorZ = playerZ; anchorY = playerY; anchorYaw = playerYawDeg
            }

            // Narrow doorway clearance check near mansion entrance
            val nearDoorway = anchorX in 11f..17f && anchorZ in -12f..4f
            val lateralOffset = (if (nearDoorway) 1.05f else 2.15f * spacing) * side
            val backOffset = if (mode == PlayerMode.DRIVING_CAR) -4.2f else -1.65f * spacing
            val rad = anchorYaw * Math3D.DEG_TO_RAD
            val targetX = anchorX + cos(rad) * lateralOffset + sin(rad) * backOffset
            val targetZ = anchorZ - sin(rad) * lateralOffset + cos(rad) * backOffset

            val dx = targetX - g.x
            val dz = targetZ - g.z
            val dist = sqrt(dx * dx + dz * dz)

            if (dist > 0.35f) {
                val moveSpeed = (dist * 3.8f).coerceIn(2.0f, if (mode == PlayerMode.DRIVING_CAR) 18f else 11.8f)
                val stepD = (moveSpeed * dt).coerceAtMost(dist)
                g.x += (dx / dist) * stepD
                g.z += (dz / dist) * stepD
                val dirYaw = Math3D.atan2Deg(dx, dz)
                g.yawDeg = Math3D.lerpAngleDeg(g.yawDeg, dirYaw, dt * 8f)
                g.speedRatio = (moveSpeed / 10f).coerceIn(0.2f, 1f)
                g.walkPhase += dt * (7.5f + g.speedRatio * 5.5f)
                g.isSaluting = false
            } else {
                g.yawDeg = Math3D.lerpAngleDeg(g.yawDeg, anchorYaw, dt * 5f)
                g.speedRatio = Math3D.smoothDamp(g.speedRatio, 0f, 8f, dt)
                if (guardConfig.saluteEnabled) {
                    g.saluteTimer += dt
                    g.isSaluting = (g.saluteTimer % 8f) < 2.2f
                } else {
                    g.isSaluting = false
                }
            }
            g.y = Math3D.smoothDamp(g.y, computeGroundOrStairHeight(g.x, g.z, anchorY), 9f, dt)
        }
    }

    // Immediate teleport/summon from the radial Vehicle Switch Wheel
    fun switchToMode(action: String, carIdx: Int = -1) {
        when (action) {
            "FOOT" -> {
                if (mode == PlayerMode.DRIVING_CAR) {
                    val c = cars[activeCarIndex]
                    playerX = c.x + cos(c.yawDeg * Math3D.DEG_TO_RAD) * 2.8f
                    playerZ = c.z - sin(c.yawDeg * Math3D.DEG_TO_RAD) * 2.8f
                    playerY = 0f
                } else if (mode == PlayerMode.FLYING_HELI) {
                    playerX = heliX + 3.2f
                    playerZ = heliZ
                    playerY = heliY
                } else if (mode == PlayerMode.JET_CABIN || mode == PlayerMode.JET_COCKPIT || mode == PlayerMode.FLYING_JET) {
                    if (jetPhase != JetPhase.PARKED) triggerJetAutoLand()
                    playerX = JET_APRON_X - 7.5f
                    playerZ = JET_APRON_Z + 5.2f
                    playerY = 0f
                }
                mode = PlayerMode.ON_FOOT
                camDistance = 10.5f
            }
            "CAR" -> {
                if (carIdx in cars.indices) activeCarIndex = carIdx
                mode = PlayerMode.DRIVING_CAR
                val c = cars[activeCarIndex]
                camYawDeg = c.yawDeg + 180f
                camPitchDeg = 16f
                camDistance = 11.5f
                showPurchaseBanner("Driving ${GarageFleet.cars[activeCarIndex].name}")
            }
            "HELI" -> {
                mode = PlayerMode.FLYING_HELI
                camYawDeg = heliYawDeg + 180f
                camPitchDeg = 18f
                camDistance = 17f
                showPurchaseBanner("Twin-Engine Helicopter Ready")
            }
            "JET" -> {
                mode = PlayerMode.JET_CABIN
                jetCabinWalkZ = 0f
                showPurchaseBanner("Boarded Sheru Air One")
            }
            "MANSION" -> {
                mode = PlayerMode.ON_FOOT
                playerX = 0f; playerY = 0f; playerZ = 10.5f
                camYawDeg = 180f; camPitchDeg = 16f; camDistance = 12f
            }
            "HELIPAD" -> {
                mode = PlayerMode.ON_FOOT
                playerX = 4.5f; playerY = HELIPAD_DECK_Y; playerZ = -6f
                camYawDeg = 90f; camPitchDeg = 16f; camDistance = 12f
            }
            "AIRPORT" -> {
                mode = PlayerMode.ON_FOOT
                playerX = JET_APRON_X - 8.5f; playerY = 0f; playerZ = JET_APRON_Z + 5.5f
                camYawDeg = -90f; camPitchDeg = 14f; camDistance = 14f
            }
        }
    }

    fun triggerJetTakeoff() {
        if (jetPhase == JetPhase.PARKED) {
            jetPhase = JetPhase.TAXI_TAKEOFF
            jetPhaseTimer = 0f
            mode = PlayerMode.FLYING_JET
            showPurchaseBanner("Runway Takeoff Initiated")
        }
    }

    fun triggerJetAutoLand() {
        if (jetPhase == JetPhase.CRUISE || jetPhase == JetPhase.TAXI_TAKEOFF) {
            jetPhase = JetPhase.AUTO_LAND
            mode = PlayerMode.FLYING_JET
            showPurchaseBanner("Auto-Landing Engaged")
        }
    }

    fun toggleJetCabinView() {
        mode = when (mode) {
            PlayerMode.JET_CABIN -> PlayerMode.JET_COCKPIT
            PlayerMode.JET_COCKPIT -> PlayerMode.JET_CABIN
            else -> PlayerMode.JET_CABIN
        }
    }

    fun handleInteract(action: InteractAction) {
        when (action) {
            InteractAction.BOARD_CAR -> {
                val nearest = findNearestCar(6.5f)
                if (nearest != null) {
                    activeCarIndex = nearest.id
                    switchToMode("CAR", nearest.id)
                }
            }
            InteractAction.EXIT_CAR -> switchToMode("FOOT")
            InteractAction.BOARD_HELI -> switchToMode("HELI")
            InteractAction.EXIT_HELI -> switchToMode("FOOT")
            InteractAction.BOARD_JET -> switchToMode("JET")
            InteractAction.EXIT_JET -> switchToMode("FOOT")
            InteractAction.JET_TOGGLE_VIEW -> toggleJetCabinView()
            InteractAction.JET_TAKEOFF -> triggerJetTakeoff()
            InteractAction.JET_AUTOLAND -> triggerJetAutoLand()
            InteractAction.USE_ELEVATOR_UP -> {
                elevatorY = playerY
                elevatorTargetY = HELIPAD_DECK_Y
                elevatorRiding = true
                showPurchaseBanner("Glass Elevator → Rooftop Helipad")
            }
            InteractAction.USE_ELEVATOR_DOWN -> {
                elevatorY = playerY
                elevatorTargetY = 0f
                elevatorRiding = true
                showPurchaseBanner("Glass Elevator → Grand Lobby")
            }
            else -> {}
        }
    }

    private fun findNearestCar(maxDist: Float): WorldCarState? {
        var best: WorldCarState? = null
        var bestD = maxDist
        for (c in cars) {
            val d = sqrt((playerX - c.x) * (playerX - c.x) + (playerZ - c.z) * (playerZ - c.z))
            if (d < bestD && abs(playerY - c.y) < 2.2f) {
                bestD = d
                best = c
            }
        }
        return best
    }

    private fun computeInteractPrompt(): InteractPrompt? {
        return when (mode) {
            PlayerMode.DRIVING_CAR -> InteractPrompt("Exit Car", GarageFleet.cars[activeCarIndex].name, InteractAction.EXIT_CAR)
            PlayerMode.FLYING_HELI -> {
                val nearFloor = heliY < 1.2f || (heliX in -17f..12f && heliZ in -16f..4f && abs(heliY - HELIPAD_Y) < 1.5f)
                if (nearFloor) InteractPrompt("Disembark", "Step onto pad", InteractAction.EXIT_HELI) else null
            }
            PlayerMode.JET_CABIN -> InteractPrompt("Cockpit View", "Walk cabin or take off", InteractAction.JET_TOGGLE_VIEW)
            PlayerMode.JET_COCKPIT -> InteractPrompt("Cabin View", "Return to lounge", InteractAction.JET_TOGGLE_VIEW)
            PlayerMode.FLYING_JET -> InteractPrompt("Auto-Land", "Return to Private Airport", InteractAction.JET_AUTOLAND)
            PlayerMode.ON_FOOT -> {
                // Check Elevator shaft
                if (abs(playerX - ELEVATOR_X) < 3.6f && abs(playerZ - ELEVATOR_Z) < 4.0f) {
                    if (playerY < 5f) return InteractPrompt("Elevator Up", "To Rooftop Helipad", InteractAction.USE_ELEVATOR_UP)
                    else return InteractPrompt("Elevator Down", "To Mansion Lobby", InteractAction.USE_ELEVATOR_DOWN)
                }
                // Check Helicopter boarding
                val dHeli = sqrt((playerX - heliX) * (playerX - heliX) + (playerZ - heliZ) * (playerZ - heliZ))
                if (dHeli < 7.0f && abs(playerY - heliY) < 2.8f) {
                    return InteractPrompt("Board Heli", "Twin-Engine VTOL", InteractAction.BOARD_HELI)
                }
                // Check Private Jet boarding stairs
                val dJet = sqrt((playerX - (jetX - 5.5f)) * (playerX - (jetX - 5.5f)) + (playerZ - (jetZ + 5.2f)) * (playerZ - (jetZ + 5.2f)))
                if (dJet < 7.5f && jetY < 1.5f) {
                    return InteractPrompt("Board Jet", "Sheru Air One", InteractAction.BOARD_JET)
                }
                // Check nearest supercar
                val nearCar = findNearestCar(6.0f)
                if (nearCar != null) {
                    return InteractPrompt("Drive", GarageFleet.cars[nearCar.id].name, InteractAction.BOARD_CAR)
                }
                null
            }
        }
    }

    private fun computeZoneName(): String = when {
        mode == PlayerMode.FLYING_JET -> "Coastal Sky Corridor"
        mode == PlayerMode.FLYING_HELI && heliY > 18f -> "Aerial Free-Roam"
        playerZ < -180f -> "Private Airport Compound"
        playerX > 70f -> "Metropolis Skyline"
        playerX > 40f -> "Coastal Highway"
        playerY > 7f -> "Rooftop Helipad & Lounge"
        playerZ in 15f..32f && playerX in -38f..38f -> "Glass Showcase Garage"
        playerX < -18f && playerZ in -14f..12f -> "Ocean Infinity Terrace"
        else -> "Cliffside Mansion Hub"
    }

    fun buildSnapshot(): HudSnapshot {
        val allMarkers = ArrayList<MiniMapMarker>(staticMarkers.size + 4)
        allMarkers.addAll(staticMarkers)
        allMarkers.add(MiniMapMarker("Heli", heliX, heliZ, MarkerType.HELI))
        allMarkers.add(MiniMapMarker("Jet", jetX, jetZ, MarkerType.JET))
        val activeCar = cars[activeCarIndex]
        allMarkers.add(MiniMapMarker("Car", activeCar.x, activeCar.z, MarkerType.SUPERCAR))
        for (g in bodyguards) {
            if (!g.hiddenInVehicle) allMarkers.add(MiniMapMarker("G${g.index + 1}", g.x, g.z, MarkerType.GUARD))
        }

        val guardLabel = when {
            mode == PlayerMode.DRIVING_CAR && GarageFleet.cars[activeCarIndex].seatsAllGuards -> "Seated in Vehicle"
            mode == PlayerMode.FLYING_HELI && heliY > 2f -> "Onboard Helicopter"
            mode == PlayerMode.FLYING_JET -> "Onboard Private Jet"
            bodyguards.any { it.isSaluting } -> "Saluting Sheru Bhai"
            else -> "Flanking Formation"
        }

        return HudSnapshot(
            mode = mode,
            playerX = playerX,
            playerY = playerY,
            playerZ = playerZ,
            headingDeg = playerYawDeg,
            speedKmh = (playerSpeed * 5.2f).toInt(),
            altitudeM = playerY.toInt().coerceAtLeast(0),
            activeCarIndex = activeCarIndex,
            activeCarName = GarageFleet.cars[activeCarIndex].name,
            headlightsOn = cars[activeCarIndex].custom.headlightsOn,
            isSprinting = sprintHeld && mode == PlayerMode.ON_FOOT && playerSpeed > 8f,
            rotorRpmPct = (heliRotorRpm * 100f).toInt(),
            jetFlightPhase = jetPhase.label,
            timeOfDayHour = timeOfDayHour,
            fps = fps,
            interactPrompt = computeInteractPrompt(),
            guardStatus = guardLabel,
            zoneName = computeZoneName(),
            markers = allMarkers,
            purchaseBanner = purchaseBannerText
        )
    }

    companion object {
        const val HELIPAD_DECK_Y = 10.4f
        const val HELIPAD_Y = 10.45f
        const val ELEVATOR_X = 13.5f
        const val ELEVATOR_Z = -6.0f
        const val JET_APRON_X = 32f
        const val JET_APRON_Z = -218f
        const val RUNWAY_X = 18f
    }
}
