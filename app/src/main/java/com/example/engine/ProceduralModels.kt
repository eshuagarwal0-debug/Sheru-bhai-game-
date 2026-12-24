package com.example.engine

import android.opengl.GLES20
import com.example.model.CarArchetype
import com.example.model.LuxuryCatalog
import com.example.model.SupercarCustomization
import com.example.model.SupercarSpec
import kotlin.math.sin

object ProceduralModels {
    private val parentMat = FloatArray(16)
    private val subMat = FloatArray(16)
    private val tmpMat = FloatArray(16)

    // Draw one of the 10 distinct supercars with custom paint, rims, spoiler, interior trim, and headlights
    fun drawSupercar(
        rc: RenderContext,
        spec: SupercarSpec,
        custom: SupercarCustomization,
        x: Float, y: Float, z: Float,
        yawDeg: Float,
        steerDeg: Float,
        wheelSpinDeg: Float,
        pitchDeg: Float = 0f,
        rollDeg: Float = 0f,
        isDetailed: Boolean = true
    ) {
        val paintHex = LuxuryCatalog.carPaints.getOrElse(custom.paintIndex) { LuxuryCatalog.carPaints[0] }.hex
        val rimHex = LuxuryCatalog.rimStyles.getOrElse(custom.rimIndex) { LuxuryCatalog.rimStyles[0] }.hex
        val trimHex = LuxuryCatalog.interiorTrims.getOrElse(custom.interiorIndex) { LuxuryCatalog.interiorTrims[0] }.hex

        Math3D.setTransform(parentMat, x, y, z, yawDeg, pitchDeg, rollDeg)
        val L = spec.length
        val W = spec.width
        val H = spec.height
        val isSuv = spec.archetype == CarArchetype.SUV_CRUISER
        val isSpeedster = spec.archetype == CarArchetype.SPEEDSTER
        val bodyBaseY = if (isSuv) 0.72f else 0.48f
        val bodyH = if (isSuv) 0.68f else 0.42f

        // Ground contact shadow plane
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        rc.drawChild(parentMat, rc.meshes.cube, 0f, 0.03f, 0f, W + 0.45f, 0.02f, L + 0.5f, 0xFF04070C, spec = 0f, alpha = 0.42f, rim = 0f)
        GLES20.glDisable(GLES20.GL_BLEND)

        // Lower carbon splitter / diffuser skirt
        rc.drawChild(parentMat, rc.meshes.cube, 0f, bodyBaseY - bodyH * 0.48f, 0f, W + 0.06f, 0.14f, L + 0.08f, 0xFF15181F, spec = 0.4f, shininess = 32f)

        // Main sculpted body chassis
        rc.drawChild(parentMat, rc.meshes.cube, 0f, bodyBaseY, 0f, W, bodyH, L, paintHex, spec = 0.92f, shininess = 96f, rim = 0.85f)

        // Archetype-specific nose & haunches
        val noseLen = when (spec.archetype) {
            CarArchetype.V12_COUPE, CarArchetype.GRAND_TOURER, CarArchetype.FLAGSHIP_V16 -> L * 0.36f
            else -> L * 0.28f
        }
        rc.drawChild(parentMat, rc.meshes.wedge, 0f, bodyBaseY + 0.08f, L * 0.5f - noseLen * 0.48f, W * 0.96f, bodyH * 0.7f, noseLen, paintHex, yawDeg = 180f, spec = 0.92f, shininess = 96f, rim = 0.85f)

        // Signature grille / intake
        val grilleHex = when (spec.archetype) {
            CarArchetype.ELECTRIC_GT -> 0xFF0D2035
            CarArchetype.FLAGSHIP_V16 -> 0xFFDAB673
            CarArchetype.GRAND_TOURER -> 0xFFCBD4E0
            else -> 0xFF0E1117
        }
        rc.drawChild(parentMat, rc.meshes.cube, 0f, bodyBaseY - 0.05f, L * 0.51f, W * 0.58f, bodyH * 0.45f, 0.08f, grilleHex, spec = 0.7f, shininess = 72f)

        // Cabin greenhouse / interior trim
        val cabinY = bodyBaseY + bodyH * 0.5f
        val cabinH = (H - cabinY).coerceAtLeast(0.32f)
        val cabinZ = when (spec.archetype) {
            CarArchetype.HYPERCAR, CarArchetype.TRACK_AERO, CarArchetype.FLAGSHIP_V16 -> 0.12f
            CarArchetype.SUV_CRUISER -> -0.22f
            else -> -0.32f
        }
        val cabinLen = when (spec.archetype) {
            CarArchetype.SUV_CRUISER -> L * 0.62f
            CarArchetype.GRAND_TOURER -> L * 0.50f
            else -> L * 0.42f
        }

        // Interior trim visible tub + seats
        rc.drawChild(parentMat, rc.meshes.cube, 0f, cabinY + 0.09f, cabinZ, W * 0.78f, 0.22f, cabinLen * 0.85f, trimHex, spec = 0.2f, shininess = 18f)
        // Twin seatbacks
        rc.drawChild(parentMat, rc.meshes.cube, -W * 0.20f, cabinY + 0.24f, cabinZ - 0.2f, 0.44f, 0.36f, 0.28f, trimHex, spec = 0.25f)
        rc.drawChild(parentMat, rc.meshes.cube, W * 0.20f, cabinY + 0.24f, cabinZ - 0.2f, 0.44f, 0.36f, 0.28f, trimHex, spec = 0.25f)

        if (isSpeedster) {
            // Wrap-around low aero windscreen + twin roll hoops
            rc.drawChild(parentMat, rc.meshes.cube, 0f, cabinY + 0.18f, cabinZ + cabinLen * 0.38f, W * 0.78f, 0.24f, 0.12f, 0xFF8CC4E8, pitchDeg = -36f, spec = 1.0f, shininess = 128f, rim = 0.9f)
            rc.drawChild(parentMat, rc.meshes.cylinder, -W * 0.22f, cabinY + 0.28f, cabinZ - 0.42f, 0.36f, 0.22f, 0.22f, paintHex, spec = 0.9f, shininess = 90f)
            rc.drawChild(parentMat, rc.meshes.cylinder, W * 0.22f, cabinY + 0.28f, cabinZ - 0.42f, 0.36f, 0.22f, 0.22f, paintHex, spec = 0.9f, shininess = 90f)
        } else {
            // Sleek tinted canopy glass + roof cap
            rc.drawChild(parentMat, rc.meshes.cube, 0f, cabinY + cabinH * 0.42f, cabinZ, W * 0.80f, cabinH * 0.82f, cabinLen, 0xFF162436, spec = 1.0f, shininess = 128f, rim = 0.95f)
            rc.drawChild(parentMat, rc.meshes.cube, 0f, cabinY + cabinH * 0.86f, cabinZ - 0.04f, W * 0.74f, 0.09f, cabinLen * 0.78f, paintHex, spec = 0.95f, shininess = 100f)
            if (isSuv) {
                // Roof rails for Titan Apex SUV
                rc.drawChild(parentMat, rc.meshes.cube, -W * 0.32f, cabinY + cabinH * 0.98f, cabinZ - 0.05f, 0.06f, 0.06f, cabinLen * 0.82f, 0xFFC5CDD8, spec = 0.8f)
                rc.drawChild(parentMat, rc.meshes.cube, W * 0.32f, cabinY + cabinH * 0.98f, cabinZ - 0.05f, 0.06f, 0.06f, cabinLen * 0.82f, 0xFFC5CDD8, spec = 0.8f)
            }
        }

        // Flagship V16 spine / Drift widebody fenders / Retro stripes
        if (spec.archetype == CarArchetype.FLAGSHIP_V16 || spec.archetype == CarArchetype.HYPERCAR) {
            rc.drawChild(parentMat, rc.meshes.cube, 0f, bodyBaseY + bodyH * 0.56f, -L * 0.25f, 0.14f, 0.18f, L * 0.38f, 0xFF181C24, spec = 0.8f)
        }
        if (spec.archetype == CarArchetype.RETRO_EXOTIC) {
            rc.drawChild(parentMat, rc.meshes.cube, 0f, bodyBaseY + bodyH * 0.51f, 0f, 0.42f, 0.03f, L * 0.96f, 0xFFEFE8D5, spec = 0.6f)
        }
        if (spec.archetype == CarArchetype.DRIFT_COUPE) {
            rc.drawChild(parentMat, rc.meshes.cube, 0f, bodyBaseY - 0.04f, -L * 0.26f, W + 0.18f, 0.28f, 1.05f, paintHex, spec = 0.9f, shininess = 80f)
        }

        // Custom Spoiler Options
        val tailZ = -L * 0.46f
        val deckY = bodyBaseY + bodyH * 0.52f
        when (custom.spoilerIndex) {
            0 -> { // Active Aero Wing
                rc.drawChild(parentMat, rc.meshes.cube, 0f, deckY + 0.22f, tailZ, W * 0.88f, 0.05f, 0.36f, 0xFF161A22, pitchDeg = 6f, spec = 0.7f)
                rc.drawChild(parentMat, rc.meshes.cube, -W * 0.28f, deckY + 0.1f, tailZ + 0.06f, 0.06f, 0.22f, 0.16f, rimHex, spec = 0.8f)
                rc.drawChild(parentMat, rc.meshes.cube, W * 0.28f, deckY + 0.1f, tailZ + 0.06f, 0.06f, 0.22f, 0.16f, rimHex, spec = 0.8f)
            }
            1 -> { // GT Carbon High Wing
                rc.drawChild(parentMat, rc.meshes.cube, 0f, deckY + 0.44f, tailZ - 0.12f, W * 1.04f, 0.06f, 0.44f, 0xFF11141A, pitchDeg = 10f, spec = 0.85f)
                rc.drawChild(parentMat, rc.meshes.cube, -W * 0.32f, deckY + 0.22f, tailZ - 0.02f, 0.07f, 0.46f, 0.22f, 0xFF11141A)
                rc.drawChild(parentMat, rc.meshes.cube, W * 0.32f, deckY + 0.22f, tailZ - 0.02f, 0.07f, 0.46f, 0.22f, 0xFF11141A)
                // Wing endplates
                rc.drawChild(parentMat, rc.meshes.cube, -W * 0.52f, deckY + 0.44f, tailZ - 0.12f, 0.04f, 0.26f, 0.50f, paintHex)
                rc.drawChild(parentMat, rc.meshes.cube, W * 0.52f, deckY + 0.44f, tailZ - 0.12f, 0.04f, 0.26f, 0.50f, paintHex)
            }
            2 -> { // Sleek Ducktail
                rc.drawChild(parentMat, rc.meshes.wedge, 0f, deckY + 0.10f, tailZ + 0.08f, W * 0.90f, 0.22f, 0.42f, paintHex, spec = 0.9f, shininess = 90f)
            }
            else -> {} // Clean Touring
        }

        // LED Headlights & Tail Light Bar
        val hlGlow = if (custom.headlightsOn) 1.0f else 0.15f
        val hlColor = if (custom.headlightsOn) 0xFFFFF7DE else 0xFF3E4856
        val hlWidth = if (spec.archetype == CarArchetype.ELECTRIC_GT) W * 0.88f else W * 0.24f
        if (spec.archetype == CarArchetype.ELECTRIC_GT) {
            rc.drawChild(parentMat, rc.meshes.cube, 0f, bodyBaseY + 0.08f, L * 0.505f, hlWidth, 0.09f, 0.06f, if (custom.headlightsOn) 0xFFD9F7FF else 0xFF3E4856, emissive = hlGlow)
        } else {
            rc.drawChild(parentMat, rc.meshes.cube, -W * 0.34f, bodyBaseY + 0.08f, L * 0.505f, hlWidth, 0.11f, 0.06f, hlColor, emissive = hlGlow)
            rc.drawChild(parentMat, rc.meshes.cube, W * 0.34f, bodyBaseY + 0.08f, L * 0.505f, hlWidth, 0.11f, 0.06f, hlColor, emissive = hlGlow)
        }
        // Signature glowing tail light bar
        rc.drawChild(parentMat, rc.meshes.cube, 0f, bodyBaseY + 0.08f, -L * 0.505f, W * 0.86f, 0.09f, 0.05f, 0xFFFF2E3A, emissive = 0.88f)
        // Twin/Quad Exhaust tips
        if (isDetailed && spec.archetype != CarArchetype.ELECTRIC_GT) {
            rc.drawChild(parentMat, rc.meshes.cylinder, -0.32f, bodyBaseY - 0.14f, -L * 0.51f, 0.14f, 0.12f, 0.14f, 0xFFD5DCE6, pitchDeg = 90f, spec = 0.9f)
            rc.drawChild(parentMat, rc.meshes.cylinder, 0.32f, bodyBaseY - 0.14f, -L * 0.51f, 0.14f, 0.12f, 0.14f, 0xFFD5DCE6, pitchDeg = 90f, spec = 0.9f)
        }

        // Translucent volumetric headlight beams at dusk/night or when driving
        if (custom.headlightsOn && rc.nightFactor > 0.25f) {
            GLES20.glEnable(GLES20.GL_BLEND)
            GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
            val beamAlpha = (0.10f + 0.22f * rc.nightFactor).coerceAtMost(0.32f)
            rc.drawChild(parentMat, rc.meshes.cone, -W * 0.32f, 0.42f, L * 0.5f + 4.4f, 2.2f, 8.8f, 1.0f, 0xFFFFF0C2, pitchDeg = -90f, emissive = 1.0f, alpha = beamAlpha, rim = 0f)
            rc.drawChild(parentMat, rc.meshes.cone, W * 0.32f, 0.42f, L * 0.5f + 4.4f, 2.2f, 8.8f, 1.0f, 0xFFFFF0C2, pitchDeg = -90f, emissive = 1.0f, alpha = beamAlpha, rim = 0f)
            GLES20.glDisable(GLES20.GL_BLEND)
        }

        // 4 Detailed Wheels + Forged Rims
        val wheelR = if (isSuv) 0.46f else 0.37f
        val wheelW = if (isSuv) 0.32f else 0.28f
        val wx = W * 0.48f
        val wzFront = L * 0.31f
        val wzRear = -L * 0.31f
        val wheels = listOf(
            Triple(-wx, wzFront, steerDeg),
            Triple(wx, wzFront, steerDeg),
            Triple(-wx, wzRear, 0f),
            Triple(wx, wzRear, 0f)
        )
        for ((wPosX, wPosZ, yaw) in wheels) {
            Math3D.setChildTransform(parentMat, subMat, tmpMat, wPosX, wheelR, wPosZ, yawDeg = yaw, pitchDeg = wheelSpinDeg)
            // Tire
            rc.drawChild(subMat, rc.meshes.wheel, 0f, 0f, 0f, wheelW, wheelR * 2f, wheelR * 2f, 0xFF121418, spec = 0.15f, shininess = 10f)
            // Rim hub
            rc.drawChild(subMat, rc.meshes.wheel, if (wPosX < 0) -0.02f else 0.02f, 0f, 0f, wheelW + 0.02f, wheelR * 1.38f, wheelR * 1.38f, rimHex, spec = 0.92f, shininess = 96f)
            if (isDetailed) {
                // Spokes
                rc.drawChild(subMat, rc.meshes.cube, if (wPosX < 0) -wheelW * 0.51f else wheelW * 0.51f, 0f, 0f, 0.03f, wheelR * 1.2f, 0.08f, 0xFF1B1E24, spec = 0.7f)
                rc.drawChild(subMat, rc.meshes.cube, if (wPosX < 0) -wheelW * 0.51f else wheelW * 0.51f, 0f, 0f, 0.03f, 0.08f, wheelR * 1.2f, 0xFF1B1E24, spec = 0.7f)
            }
        }
    }

    // Sleek Twin-Engine Luxury Helicopter (matte obsidian + champagne gold accent)
    fun drawHelicopter(
        rc: RenderContext,
        x: Float, y: Float, z: Float,
        yawDeg: Float, pitchDeg: Float, rollDeg: Float,
        mainRotorAngleDeg: Float,
        rotorRpmNorm: Float
    ) {
        Math3D.setTransform(parentMat, x, y, z, yawDeg, pitchDeg, rollDeg)

        // Landing skids
        rc.drawChild(parentMat, rc.meshes.cube, -1.25f, 0.12f, 0.1f, 0.14f, 0.14f, 4.6f, 0xFF282D36, spec = 0.6f)
        rc.drawChild(parentMat, rc.meshes.cube, 1.25f, 0.12f, 0.1f, 0.14f, 0.14f, 4.6f, 0xFF282D36, spec = 0.6f)
        for (sz in floatArrayOf(-1.2f, 1.2f)) {
            rc.drawChild(parentMat, rc.meshes.cube, -1.0f, 0.55f, sz, 0.10f, 0.92f, 0.12f, 0xFF282D36, rollDeg = -22f)
            rc.drawChild(parentMat, rc.meshes.cube, 1.0f, 0.55f, sz, 0.10f, 0.92f, 0.12f, 0xFF282D36, rollDeg = 22f)
        }

        // Sleek sculpted fuselage
        rc.drawChild(parentMat, rc.meshes.sphere, 0f, 1.65f, 0.3f, 2.35f, 1.85f, 5.2f, 0xFF141B26, spec = 0.92f, shininess = 96f, rim = 0.85f)
        // Gold executive stripe
        rc.drawChild(parentMat, rc.meshes.cube, 0f, 1.48f, -0.35f, 2.32f, 0.18f, 4.2f, 0xFFD9B468, spec = 0.9f, shininess = 100f)
        // Wrap-around tinted glass canopy
        rc.drawChild(parentMat, rc.meshes.sphere, 0f, 1.86f, 1.48f, 1.98f, 1.28f, 2.35f, 0xFF1B3550, spec = 1.0f, shininess = 128f, rim = 1.0f)
        // Twin top turbine cowling pods
        rc.drawChild(parentMat, rc.meshes.cylinder, -0.52f, 2.55f, -0.25f, 0.68f, 2.1f, 0.68f, 0xFF1D2634, pitchDeg = 90f, spec = 0.8f)
        rc.drawChild(parentMat, rc.meshes.cylinder, 0.52f, 2.55f, -0.25f, 0.68f, 2.1f, 0.68f, 0xFF1D2634, pitchDeg = 90f, spec = 0.8f)
        // Tail boom
        rc.drawChild(parentMat, rc.meshes.cube, 0f, 1.82f, -3.9f, 0.58f, 0.64f, 4.8f, 0xFF141B26, spec = 0.8f)
        rc.drawChild(parentMat, rc.meshes.cube, 0f, 1.82f, -3.9f, 0.62f, 0.11f, 4.6f, 0xFFD9B468, spec = 0.9f)
        // Vertical & horizontal stabilizer fins
        rc.drawChild(parentMat, rc.meshes.cube, 0f, 2.32f, -6.25f, 0.16f, 1.75f, 1.05f, 0xFF141B26, pitchDeg = -18f)
        rc.drawChild(parentMat, rc.meshes.cube, 0f, 1.82f, -5.65f, 2.1f, 0.10f, 0.58f, 0xFFD9B468, spec = 0.85f)

        // Navigation strobe lights
        val blink = sin(rc.timeSec * 8f) > 0.25f
        rc.drawChild(parentMat, rc.meshes.sphere, 0f, 3.22f, -6.38f, 0.22f, 0.22f, 0.22f, if (blink) 0xFFFF3038 else 0xFF66181A, emissive = if (blink) 1f else 0.2f)
        rc.drawChild(parentMat, rc.meshes.sphere, -1.16f, 1.55f, 0.7f, 0.16f, 0.16f, 0.16f, 0xFFFF3038, emissive = 0.95f)
        rc.drawChild(parentMat, rc.meshes.sphere, 1.16f, 1.55f, 0.7f, 0.16f, 0.16f, 0.16f, 0xFF28F078, emissive = 0.95f)

        // Main Rotor Mast + 4 Blades
        rc.drawChild(parentMat, rc.meshes.cylinder, 0f, 2.95f, 0.0f, 0.28f, 0.65f, 0.28f, 0xFF3A414C, spec = 0.8f)
        Math3D.setChildTransform(parentMat, subMat, tmpMat, 0f, 3.28f, 0f, yawDeg = mainRotorAngleDeg)
        for (i in 0 until 4) {
            val a = i * 90f
            rc.drawChild(subMat, rc.meshes.cube, 0f, 0f, 0f, 0.24f, 0.05f, 10.6f, 0xFF181C22, yawDeg = a, spec = 0.5f)
            rc.drawChild(subMat, rc.meshes.cube, 0f, 0.01f, 0f, 0.26f, 0.04f, 0.5f, 0xFFD9B468, yawDeg = a)
        }
        // Motion blur disc when spinning fast
        if (rotorRpmNorm > 0.35f) {
            GLES20.glEnable(GLES20.GL_BLEND)
            GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
            rc.drawChild(parentMat, rc.meshes.cylinder, 0f, 3.26f, 0f, 10.4f, 0.03f, 10.4f, 0xFF222A35, alpha = rotorRpmNorm * 0.28f, spec = 0.4f)
            GLES20.glDisable(GLES20.GL_BLEND)
        }

        // Tail Rotor
        Math3D.setChildTransform(parentMat, subMat, tmpMat, 0.24f, 2.48f, -6.32f, rollDeg = 0f, pitchDeg = mainRotorAngleDeg * 3.1f)
        rc.drawChild(subMat, rc.meshes.cube, 0f, 0f, 0f, 0.06f, 1.55f, 0.14f, 0xFFD9B468, emissive = 0.15f)
        rc.drawChild(subMat, rc.meshes.cube, 0f, 0f, 0f, 0.06f, 0.14f, 1.55f, 0xFF1B2028)
    }

    // Long-Range Luxury Private Jet ("Sheru Air One") with visible cabin interior & boarding stairs option
    fun drawPrivateJet(
        rc: RenderContext,
        x: Float, y: Float, z: Float,
        yawDeg: Float, pitchDeg: Float, rollDeg: Float,
        showBoardingStairs: Boolean,
        cabinViewActive: Boolean
    ) {
        Math3D.setTransform(parentMat, x, y, z, yawDeg, pitchDeg, rollDeg)

        // Landing gear (retractable feel when flying higher)
        if (y < 4.0f) {
            rc.drawChild(parentMat, rc.meshes.cylinder, 0f, 0.9f, 6.2f, 0.20f, 1.8f, 0.20f, 0xFF9EA8B5)
            rc.drawChild(parentMat, rc.meshes.wheel, 0f, 0.28f, 6.2f, 0.42f, 0.56f, 0.56f, 0xFF16191F)
            for (gx in floatArrayOf(-2.4f, 2.4f)) {
                rc.drawChild(parentMat, rc.meshes.cylinder, gx, 0.9f, -1.0f, 0.24f, 1.8f, 0.24f, 0xFF9EA8B5)
                rc.drawChild(parentMat, rc.meshes.wheel, gx, 0.34f, -1.0f, 0.52f, 0.68f, 0.68f, 0xFF16191F)
            }
        }

        // Fuselage body
        if (!cabinViewActive) {
            rc.drawChild(parentMat, rc.meshes.cylinder, 0f, 2.55f, 0f, 2.9f, 16.5f, 2.9f, 0xFFF4F1EB, pitchDeg = 90f, spec = 0.92f, shininess = 100f, rim = 0.7f)
            // Nose cone
            rc.drawChild(parentMat, rc.meshes.sphere, 0f, 2.45f, 8.2f, 2.75f, 2.35f, 5.2f, 0xFFF4F1EB, spec = 0.92f, shininess = 100f)
            // Cockpit wrap windshield
            rc.drawChild(parentMat, rc.meshes.cube, 0f, 2.95f, 8.5f, 1.85f, 0.75f, 1.8f, 0xFF12263A, pitchDeg = 22f, spec = 1.0f, shininess = 128f)
            // Luxury champagne gold cheatline stripe
            rc.drawChild(parentMat, rc.meshes.cube, 0f, 2.25f, 0.4f, 2.96f, 0.24f, 16.0f, 0xFFD9B266, spec = 0.9f)
            // Oval illuminated cabin windows along both sides
            for (i in 0..6) {
                val wz = -4.2f + i * 1.55f
                rc.drawChild(parentMat, rc.meshes.cube, -1.46f, 2.68f, wz, 0.08f, 0.42f, 0.32f, 0xFFFFDF9B, emissive = 0.75f)
                rc.drawChild(parentMat, rc.meshes.cube, 1.46f, 2.68f, wz, 0.08f, 0.42f, 0.32f, 0xFFFFDF9B, emissive = 0.75f)
            }
        } else {
            // Walkable luxury cabin cutaway interior!
            rc.drawChild(parentMat, rc.meshes.cube, 0f, 1.4f, 0f, 2.8f, 0.16f, 14.5f, 0xFF423225, spec = 0.2f) // plush carpet/walnut floor
            rc.drawChild(parentMat, rc.meshes.cube, 0f, 1.49f, 0f, 0.78f, 0.03f, 14.0f, 0xFFD9B266, spec = 0.3f) // gold aisle runner
            // Soft curved sidewalls
            rc.drawChild(parentMat, rc.meshes.cube, -1.42f, 2.45f, 0f, 0.12f, 2.1f, 14.5f, 0xFFF2ECE0, spec = 0.18f)
            rc.drawChild(parentMat, rc.meshes.cube, 1.42f, 2.45f, 0f, 0.12f, 2.1f, 14.5f, 0xFFF2ECE0, spec = 0.18f)
            // Warm LED ambient ceiling strips
            rc.drawChild(parentMat, rc.meshes.cube, -1.25f, 3.35f, 0f, 0.10f, 0.08f, 14.0f, 0xFFFFD88E, emissive = 1.0f)
            rc.drawChild(parentMat, rc.meshes.cube, 1.25f, 3.35f, 0f, 0.10f, 0.08f, 14.0f, 0xFFFFD88E, emissive = 1.0f)
            // Glowing cabin windows
            for (i in 0..5) {
                val wz = -3.6f + i * 1.65f
                rc.drawChild(parentMat, rc.meshes.cube, -1.35f, 2.55f, wz, 0.05f, 0.55f, 0.45f, 0xFFB8E2FF, emissive = 0.75f)
                rc.drawChild(parentMat, rc.meshes.cube, 1.35f, 2.55f, wz, 0.05f, 0.55f, 0.45f, 0xFFB8E2FF, emissive = 0.75f)
                // Reclining cream leather executive seats
                for (sx in floatArrayOf(-0.88f, 0.88f)) {
                    rc.drawChild(parentMat, rc.meshes.cube, sx, 1.82f, wz, 0.62f, 0.32f, 0.58f, 0xFFF4EDE2, spec = 0.28f)
                    rc.drawChild(parentMat, rc.meshes.cube, sx, 2.28f, wz - 0.22f, 0.60f, 0.78f, 0.18f, 0xFFF4EDE2, pitchDeg = -14f)
                    rc.drawChild(parentMat, rc.meshes.cube, sx, 2.02f, wz, 0.68f, 0.08f, 0.46f, 0xFFD9B266, spec = 0.7f)
                }
            }
            // Cockpit glare shield & dual glass displays ahead
            rc.drawChild(parentMat, rc.meshes.cube, 0f, 2.35f, 6.2f, 2.4f, 0.85f, 0.9f, 0xFF1A2029)
            rc.drawChild(parentMat, rc.meshes.cube, -0.52f, 2.55f, 5.7f, 0.65f, 0.36f, 0.06f, 0xFF34D0E8, emissive = 0.95f)
            rc.drawChild(parentMat, rc.meshes.cube, 0.52f, 2.55f, 5.7f, 0.65f, 0.36f, 0.06f, 0xFF34D0E8, emissive = 0.95f)
        }

        // Swept Long-Range Wings + Winglets
        rc.drawChild(parentMat, rc.meshes.cube, -6.2f, 1.95f, -0.5f, 10.6f, 0.28f, 2.8f, 0xFFECE8E0, yawDeg = 22f, spec = 0.85f)
        rc.drawChild(parentMat, rc.meshes.cube, 6.2f, 1.95f, -0.5f, 10.6f, 0.28f, 2.8f, 0xFFECE8E0, yawDeg = -22f, spec = 0.85f)
        // Wingtips / gold winglets
        rc.drawChild(parentMat, rc.meshes.cube, -11.0f, 2.65f, -2.5f, 0.14f, 1.45f, 1.15f, 0xFFD9B266, rollDeg = 18f)
        rc.drawChild(parentMat, rc.meshes.cube, 11.0f, 2.65f, -2.5f, 0.14f, 1.45f, 1.15f, 0xFFD9B266, rollDeg = -18f)
        // Navigation lights
        rc.drawChild(parentMat, rc.meshes.sphere, -11.1f, 3.2f, -2.5f, 0.28f, 0.28f, 0.28f, 0xFFFF3038, emissive = 1f)
        rc.drawChild(parentMat, rc.meshes.sphere, 11.1f, 3.2f, -2.5f, 0.28f, 0.28f, 0.28f, 0xFF28F078, emissive = 1f)

        // Rear Twin Turbofan Engines
        for (ex in floatArrayOf(-2.45f, 2.45f)) {
            rc.drawChild(parentMat, rc.meshes.cylinder, ex, 3.0f, -5.2f, 1.38f, 3.4f, 1.38f, 0xFFECE8E0, pitchDeg = 90f, spec = 0.85f)
            rc.drawChild(parentMat, rc.meshes.cylinder, ex, 3.0f, -3.5f, 1.15f, 0.22f, 1.15f, 0xFF1E242E, pitchDeg = 90f, spec = 0.9f)
            rc.drawChild(parentMat, rc.meshes.cube, ex * 0.65f, 2.85f, -5.2f, 1.2f, 0.22f, 1.4f, 0xFFD9B266)
        }

        // Tall Luxury T-Tail
        rc.drawChild(parentMat, rc.meshes.cube, 0f, 5.15f, -7.8f, 0.34f, 4.9f, 2.9f, 0xFF141D2B, pitchDeg = -26f, spec = 0.9f)
        rc.drawChild(parentMat, rc.meshes.cube, 0f, 7.2f, -9.0f, 6.2f, 0.22f, 1.65f, 0xFFF4F1EB, spec = 0.85f)
        rc.drawChild(parentMat, rc.meshes.cube, 0f, 5.45f, -7.6f, 0.40f, 0.45f, 2.5f, 0xFFD9B266, pitchDeg = -26f)

        // Boarding Stairs when parked at Private Airport apron
        if (showBoardingStairs && y < 0.8f) {
            rc.drawChild(parentMat, rc.meshes.cube, -3.6f, 1.15f, 5.2f, 1.4f, 0.16f, 4.6f, 0xFFD9B266, yawDeg = -90f, rollDeg = -26f)
            for (s in 0..5) {
                rc.drawChild(parentMat, rc.meshes.cube, -1.9f - s * 0.56f, 1.95f - s * 0.31f, 5.2f, 0.52f, 0.12f, 1.25f, 0xFFF2ECE0)
            }
            // Red VIP carpet at base of stairs
            rc.drawChild(parentMat, rc.meshes.cube, -6.2f, 0.04f, 5.2f, 3.6f, 0.03f, 1.45f, 0xFFA6202C, spec = 0.1f)
        }
    }

    // Playable Sheru Bhai or Loyal AI Bodyguard (sharp tailored suit, sunglasses, walk cycle, salute)
    fun drawCharacter(
        rc: RenderContext,
        x: Float, y: Float, z: Float,
        yawDeg: Float,
        suitHex: Long,
        accentHex: Long,
        skinHex: Long,
        speedRatio: Float,
        isBodyguard: Boolean,
        isSaluting: Boolean,
        walkPhase: Float
    ) {
        Math3D.setTransform(parentMat, x, y, z, yawDeg)
        val swing = sin(walkPhase) * 26f * speedRatio.coerceIn(0f, 1f)
        val bob = kotlin.math.abs(sin(walkPhase)) * 0.05f * speedRatio.coerceIn(0f, 1f)

        // Contact shadow
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        rc.drawChild(parentMat, rc.meshes.cylinder, 0f, 0.03f, 0f, 0.82f, 0.02f, 0.82f, 0xFF06090F, alpha = 0.38f, spec = 0f, rim = 0f)
        GLES20.glDisable(GLES20.GL_BLEND)

        // Shoes & Legs
        rc.drawChild(parentMat, rc.meshes.cube, -0.13f, 0.45f, 0f, 0.18f, 0.84f, 0.20f, suitHex, pitchDeg = swing, spec = 0.18f)
        rc.drawChild(parentMat, rc.meshes.cube, 0.13f, 0.45f, 0f, 0.18f, 0.84f, 0.20f, suitHex, pitchDeg = -swing, spec = 0.18f)
        rc.drawChild(parentMat, rc.meshes.cube, -0.13f, 0.06f, 0.04f, 0.19f, 0.12f, 0.28f, 0xFF0E1014, spec = 0.7f)
        rc.drawChild(parentMat, rc.meshes.cube, 0.13f, 0.06f, 0.04f, 0.19f, 0.12f, 0.28f, 0xFF0E1014, spec = 0.7f)

        // Tailored Suit Jacket Torso
        val torsoY = 1.24f + bob
        val shoulderScale = if (isBodyguard) 1.12f else 1.04f
        rc.drawChild(parentMat, rc.meshes.cube, 0f, torsoY, 0f, 0.56f * shoulderScale, 0.72f, 0.29f, suitHex, spec = 0.28f, rim = 0.35f)
        // Dress Shirt V + Tie / Pocket Square Accent
        rc.drawChild(parentMat, rc.meshes.cube, 0f, torsoY + 0.10f, 0.145f, 0.16f, 0.46f, 0.03f, 0xFFF7F4EC, spec = 0.2f)
        rc.drawChild(parentMat, rc.meshes.cube, 0f, torsoY + 0.08f, 0.16f, 0.055f, 0.38f, 0.02f, accentHex, spec = 0.8f)
        if (!isBodyguard) {
            // Sheru Bhai signature gold lapel pocket square
            rc.drawChild(parentMat, rc.meshes.cube, 0.16f, torsoY + 0.18f, 0.155f, 0.08f, 0.05f, 0.02f, 0xFFE5C07B, spec = 0.9f)
        }

        // Arms (salute animation for bodyguards!)
        val leftArmPitch = -swing
        val rightArmPitch = if (isSaluting && speedRatio < 0.15f) -135f else swing
        val rightArmRoll = if (isSaluting && speedRatio < 0.15f) -18f else 0f
        val armX = 0.36f * shoulderScale
        rc.drawChild(parentMat, rc.meshes.cube, -armX, torsoY + 0.02f, 0f, 0.16f, 0.64f, 0.17f, suitHex, pitchDeg = leftArmPitch)
        rc.drawChild(parentMat, rc.meshes.cube, -armX, torsoY - 0.30f, 0f, 0.12f, 0.13f, 0.13f, skinHex)
        rc.drawChild(parentMat, rc.meshes.cube, armX, torsoY + 0.02f + (if (isSaluting && speedRatio < 0.15f) 0.18f else 0f), if (isSaluting && speedRatio < 0.15f) 0.16f else 0f, 0.16f, 0.64f, 0.17f, suitHex, pitchDeg = rightArmPitch, rollDeg = rightArmRoll)
        if (!(isSaluting && speedRatio < 0.15f)) {
            rc.drawChild(parentMat, rc.meshes.cube, armX, torsoY - 0.30f, 0f, 0.12f, 0.13f, 0.13f, skinHex)
        }

        // Head + Styled Hair + Designer Sunglasses
        val headY = 1.78f + bob
        rc.drawChild(parentMat, rc.meshes.sphere, 0f, headY, 0f, 0.32f, 0.35f, 0.32f, skinHex, spec = 0.22f)
        // Hair crown
        rc.drawChild(parentMat, rc.meshes.cube, 0f, headY + 0.13f, -0.02f, 0.31f, 0.14f, 0.31f, 0xFF1A1614, spec = 0.3f)
        // Dark sunglasses
        rc.drawChild(parentMat, rc.meshes.cube, 0f, headY + 0.03f, 0.145f, 0.26f, 0.08f, 0.05f, 0xFF0B0E14, spec = 0.95f, shininess = 120f)
        if (isBodyguard) {
            // Subtle coiled earpiece highlight
            rc.drawChild(parentMat, rc.meshes.sphere, -0.17f, headY - 0.02f, -0.02f, 0.05f, 0.05f, 0.05f, 0xFFE5C07B, emissive = 0.5f)
        }
    }
}
