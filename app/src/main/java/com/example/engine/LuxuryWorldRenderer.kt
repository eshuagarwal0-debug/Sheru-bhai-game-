package com.example.engine

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.model.LuxuryCatalog
import com.example.model.PlayerMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class LuxuryWorldRenderer(private val sim: WorldSimulation) : GLSurfaceView.Renderer {
    private lateinit var shaders: ShaderPrograms
    private lateinit var meshes: MeshPrimitives
    private lateinit var rc: RenderContext

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val skyMvp = FloatArray(16)
    private val waterModel = FloatArray(16)
    private val waterMvp = FloatArray(16)

    // Dynamic lighting color scratch arrays
    private val sunDir = FloatArray(3)
    private val sunColor = FloatArray(3)
    private val skyAmbient = FloatArray(3)
    private val groundAmbient = FloatArray(3)
    private val fogColor = FloatArray(3)
    private val skyTop = FloatArray(3)
    private val skyMid = FloatArray(3)
    private val skyHorizon = FloatArray(3)
    private val waterColor = FloatArray(3)
    private val waterDeep = FloatArray(3)

    // Day-Night keyframes
    private val dayTop = floatArrayOf(0.14f, 0.45f, 0.85f)
    private val dayMid = floatArrayOf(0.42f, 0.72f, 0.94f)
    private val dayHor = floatArrayOf(0.78f, 0.88f, 0.96f)
    private val sunsetTop = floatArrayOf(0.13f, 0.19f, 0.39f)
    private val sunsetMid = floatArrayOf(0.55f, 0.36f, 0.42f)
    private val sunsetHor = floatArrayOf(0.98f, 0.62f, 0.35f)
    private val nightTop = floatArrayOf(0.02f, 0.04f, 0.10f)
    private val nightMid = floatArrayOf(0.05f, 0.09f, 0.19f)
    private val nightHor = floatArrayOf(0.09f, 0.14f, 0.25f)

    private var lastFrameNs = System.nanoTime()

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthFunc(GLES20.GL_LEQUAL)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)
        GLES20.glClearColor(0.06f, 0.11f, 0.20f, 1f)

        shaders = ShaderPrograms()
        meshes = MeshPrimitives()
        rc = RenderContext(shaders, meshes)
        lastFrameNs = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val aspect = width.toFloat() / height.coerceAtLeast(1).toFloat()
        Matrix.perspectiveM(projMatrix, 0, 56f, aspect, 0.5f, 950f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = ((now - lastFrameNs) / 1_000_000_000.0f).coerceIn(0.001f, 0.05f)
        lastFrameNs = now
        rc.timeSec += dt

        // Step authoritative 3D simulation
        sim.step(dt)

        computeDynamicLighting(sim.timeOfDayHour)
        updateCamera()

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        // 1. Sky Dome Pass
        drawSkyDome()

        // 2. Main World Geometry Pass
        val preset = sim.graphicsPreset
        val fogDensity = when (preset) {
            com.example.model.GraphicsPreset.LOW -> 0.0038f
            com.example.model.GraphicsPreset.MEDIUM -> 0.0026f
            com.example.model.GraphicsPreset.HIGH -> 0.0020f
            com.example.model.GraphicsPreset.ULTRA -> 0.0015f
        }
        rc.beginMainPass(sunDir, sunColor, skyAmbient, groundAmbient, fogColor, fogDensity)

        WorldArchitecture.drawCoastalGroundAndRoads(rc, preset)
        WorldArchitecture.drawMansionHub(rc, sim.mansionConfig, sim.elevatorY)
        WorldArchitecture.drawShowcaseGarage(rc, sim.mansionConfig)
        WorldArchitecture.drawPrivateAirport(rc)
        WorldArchitecture.drawCitySkyline(rc, preset)
        WorldArchitecture.drawPalmTreesAndYachts(rc, preset)

        // 3. All 10 Distinct Drivable Supercars (with distance LOD detail!)
        for (car in sim.cars) {
            val dist = kotlin.math.abs(rc.camX - car.x) + kotlin.math.abs(rc.camZ - car.z)
            if (dist < preset.drawDistance) {
                val spec = com.example.model.GarageFleet.cars[car.id]
                ProceduralModels.drawSupercar(
                    rc, spec, car.custom,
                    car.x, car.y, car.z,
                    car.yawDeg, car.steerDeg, car.wheelSpinDeg,
                    car.bodyPitchDeg, car.bodyRollDeg,
                    isDetailed = dist < 68f || preset == com.example.model.GraphicsPreset.ULTRA
                )
            }
        }

        // 4. Personal Twin-Engine Luxury Helicopter
        ProceduralModels.drawHelicopter(
            rc,
            sim.heliX, sim.heliY, sim.heliZ,
            sim.heliYawDeg, sim.heliPitchDeg, sim.heliRollDeg,
            sim.heliRotorAngle, sim.heliRotorRpm
        )

        // 5. Long-Range Private Jet ("Sheru Air One")
        val cabinActive = sim.mode == PlayerMode.JET_CABIN || sim.mode == PlayerMode.JET_COCKPIT
        ProceduralModels.drawPrivateJet(
            rc,
            sim.jetX, sim.jetY, sim.jetZ,
            sim.jetYawDeg, sim.jetPitchDeg, sim.jetRollDeg,
            showBoardingStairs = sim.jetPhase == JetPhase.PARKED,
            cabinViewActive = cabinActive
        )

        // 6. Playable Sheru Bhai (visible when on foot)
        if (sim.mode == PlayerMode.ON_FOOT) {
            ProceduralModels.drawCharacter(
                rc,
                sim.playerX, sim.playerY, sim.playerZ,
                sim.playerYawDeg,
                suitHex = 0xFF152034, // Sharp obsidian-navy tailored blazer
                accentHex = 0xFFE5C07B, // Signature champagne gold tie
                skinHex = 0xFFD9A781,
                speedRatio = (sim.playerSpeed / 10f).coerceIn(0f, 1f),
                isBodyguard = false,
                isSaluting = false,
                walkPhase = sim.walkPhase
            )
        }

        // 7. Two Loyal AI Bodyguards
        val guardSuit = LuxuryCatalog.guardSuits.getOrElse(sim.guardConfig.suitIndex) { LuxuryCatalog.guardSuits[0] }
        for (g in sim.bodyguards) {
            if (!g.hiddenInVehicle) {
                ProceduralModels.drawCharacter(
                    rc,
                    g.x, g.y, g.z,
                    g.yawDeg,
                    suitHex = guardSuit.hex,
                    accentHex = guardSuit.secondaryHex,
                    skinHex = if (g.index == 0) 0xFFC8926E else 0xFFE0B493,
                    speedRatio = g.speedRatio,
                    isBodyguard = true,
                    isSaluting = g.isSaluting,
                    walkPhase = g.walkPhase
                )
            }
        }

        // 8. Animated Water Pass (Coastal Ocean + Customizable Infinity Pool!)
        drawWaterPass(fogDensity)
    }

    private fun computeDynamicLighting(hour: Float) {
        // 0..24 hour angle: sunrise ~6, noon ~12, golden sunset ~17.6, midnight ~0
        val sunElev = sin((hour - 6.0f) * PI.toFloat() / 12.0f)
        val sunAz = (hour - 6.0f) * PI.toFloat() / 12.0f
        sunDir[0] = cos(sunAz) * 0.72f
        sunDir[1] = if (sunElev > -0.15f) sunElev.coerceAtLeast(0.14f) else 0.55f // moon when night
        sunDir[2] = -0.52f

        val nightT = when {
            hour in 20.0f..24.0f || hour in 0.0f..5.0f -> 1f
            hour in 18.2f..20.0f -> (hour - 18.2f) / 1.8f
            hour in 5.0f..6.5f -> 1f - (hour - 5.0f) / 1.5f
            else -> 0f
        }
        val sunsetT = when {
            hour in 16.0f..18.5f -> 1f - kotlin.math.abs(hour - 17.5f) / 1.5f
            hour in 5.5f..7.5f -> 1f - kotlin.math.abs(hour - 6.5f) / 1.0f
            else -> 0f
        }.coerceIn(0f, 1f)

        rc.nightFactor = nightT

        Math3D.lerpColor(dayTop, sunsetTop, sunsetT, skyTop)
        Math3D.lerpColor(skyTop, nightTop, nightT, skyTop)

        Math3D.lerpColor(dayMid, sunsetMid, sunsetT, skyMid)
        Math3D.lerpColor(skyMid, nightMid, nightT, skyMid)

        Math3D.lerpColor(dayHor, sunsetHor, sunsetT, skyHorizon)
        Math3D.lerpColor(skyHorizon, nightHor, nightT, skyHorizon)

        fogColor[0] = skyHorizon[0]
        fogColor[1] = skyHorizon[1]
        fogColor[2] = skyHorizon[2]

        // Sun / Moon Light Color
        val daySun = floatArrayOf(1.0f, 0.96f, 0.88f)
        val goldSun = floatArrayOf(1.0f, 0.68f, 0.36f)
        val moonLit = floatArrayOf(0.42f, 0.56f, 0.82f)
        Math3D.lerpColor(daySun, goldSun, sunsetT, sunColor)
        Math3D.lerpColor(sunColor, moonLit, nightT, sunColor)

        // Hemisphere ambient
        val dSky = floatArrayOf(0.55f, 0.68f, 0.84f)
        val nSky = floatArrayOf(0.16f, 0.22f, 0.36f)
        Math3D.lerpColor(dSky, nSky, nightT, skyAmbient)

        val dGnd = floatArrayOf(0.32f, 0.28f, 0.24f)
        val nGnd = floatArrayOf(0.08f, 0.09f, 0.14f)
        Math3D.lerpColor(dGnd, nGnd, nightT, groundAmbient)
    }

    private fun updateCamera() {
        var eyeX: Float
        var eyeY: Float
        var eyeZ: Float
        var tgtX: Float
        var tgtY: Float
        var tgtZ: Float

        when (sim.mode) {
            PlayerMode.JET_CABIN -> {
                val rad = sim.jetYawDeg * Math3D.DEG_TO_RAD
                tgtX = sim.jetX + sin(rad) * (sim.jetCabinWalkZ + 4.5f)
                tgtZ = sim.jetZ + cos(rad) * (sim.jetCabinWalkZ + 4.5f)
                tgtY = sim.jetY + 2.3f
                eyeX = sim.jetX + sin(rad) * (sim.jetCabinWalkZ - 2.8f)
                eyeZ = sim.jetZ + cos(rad) * (sim.jetCabinWalkZ - 2.8f)
                eyeY = sim.jetY + 2.8f
            }
            PlayerMode.JET_COCKPIT -> {
                val rad = sim.jetYawDeg * Math3D.DEG_TO_RAD
                eyeX = sim.jetX + sin(rad) * 6.2f
                eyeZ = sim.jetZ + cos(rad) * 6.2f
                eyeY = sim.jetY + 3.05f
                tgtX = sim.jetX + sin(rad) * 28f
                tgtZ = sim.jetZ + cos(rad) * 28f
                tgtY = sim.jetY + 2.4f - sim.jetPitchDeg * 0.25f
            }
            else -> {
                val dist = when (sim.mode) {
                    PlayerMode.FLYING_JET -> 26f
                    PlayerMode.FLYING_HELI -> 17f
                    PlayerMode.DRIVING_CAR -> 11.2f
                    else -> sim.camDistance
                }
                val yawR = sim.camYawDeg * Math3D.DEG_TO_RAD
                val pitchR = sim.camPitchDeg.coerceIn(6f, 65f) * Math3D.DEG_TO_RAD
                tgtX = sim.playerX
                tgtY = sim.playerY + when (sim.mode) {
                    PlayerMode.FLYING_JET -> 3.0f
                    PlayerMode.FLYING_HELI -> 2.4f
                    PlayerMode.DRIVING_CAR -> 1.6f
                    else -> 1.85f
                }
                tgtZ = sim.playerZ
                eyeX = tgtX + sin(yawR) * cos(pitchR) * dist
                eyeY = (tgtY + sin(pitchR) * dist).coerceAtLeast(1.2f)
                eyeZ = tgtZ + cos(yawR) * cos(pitchR) * dist
            }
        }

        rc.camX = eyeX
        rc.camY = eyeY
        rc.camZ = eyeZ
        Matrix.setLookAtM(viewMatrix, 0, eyeX, eyeY, eyeZ, tgtX, tgtY, tgtZ, 0f, 1f, 0f)
        Matrix.multiplyMM(rc.vpMatrix, 0, projMatrix, 0, viewMatrix, 0)
    }

    private fun drawSkyDome() {
        GLES20.glDepthMask(false)
        GLES20.glUseProgram(shaders.skyProgram)
        Math3D.setTransform(waterModel, rc.camX, rc.camY, rc.camZ, 0f, 0f, 0f, 520f, 520f, 520f)
        Matrix.multiplyMM(skyMvp, 0, rc.vpMatrix, 0, waterModel, 0)
        GLES20.glUniformMatrix4fv(shaders.sMvp, 1, false, skyMvp, 0)
        GLES20.glUniform3fv(shaders.sTopColor, 1, skyTop, 0)
        GLES20.glUniform3fv(shaders.sMidColor, 1, skyMid, 0)
        GLES20.glUniform3fv(shaders.sHorizonColor, 1, skyHorizon, 0)
        GLES20.glUniform3fv(shaders.sSunDir, 1, sunDir, 0)
        GLES20.glUniform3fv(shaders.sSunColor, 1, sunColor, 0)
        meshes.skySphere.draw(shaders.sPos, -1)
        GLES20.glDepthMask(true)
    }

    private fun drawWaterPass(fogDensity: Float) {
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        GLES20.glUseProgram(shaders.waterProgram)
        GLES20.glUniform3fv(shaders.wSunDir, 1, sunDir, 0)
        GLES20.glUniform3fv(shaders.wSunColor, 1, sunColor, 0)
        GLES20.glUniform3fv(shaders.wFogColor, 1, fogColor, 0)
        GLES20.glUniform1f(shaders.wFogDensity, fogDensity)
        GLES20.glUniform3f(shaders.wCamPos, rc.camX, rc.camY, rc.camZ)
        GLES20.glUniform1f(shaders.wTime, rc.timeSec)

        // Vast Coastal Ocean stretching West & South
        Math3D.hexToRgb(0xFF1A96A8, waterColor)
        Math3D.hexToRgb(0xFF0A3252, waterDeep)
        GLES20.glUniform3fv(shaders.wColor, 1, waterColor, 0)
        GLES20.glUniform3fv(shaders.wDeepColor, 1, waterDeep, 0)
        GLES20.glUniform1f(shaders.wWaveAmp, 0.28f)
        GLES20.glUniform1f(shaders.wAlpha, 0.92f)
        Math3D.setTransform(waterModel, -230f, -1.1f, -30f, 0f, 0f, 0f, 380f, 1f, 760f)
        Matrix.multiplyMM(waterMvp, 0, rc.vpMatrix, 0, waterModel, 0)
        GLES20.glUniformMatrix4fv(shaders.wMvp, 1, false, waterMvp, 0)
        GLES20.glUniformMatrix4fv(shaders.wModel, 1, false, waterModel, 0)
        meshes.plane.draw(shaders.wPos, -1)

        // Customizable Mansion Infinity Pool Water
        val poolSwatch = LuxuryCatalog.poolTints.getOrElse(sim.mansionConfig.poolTintIndex) { LuxuryCatalog.poolTints[0] }
        Math3D.hexToRgb(poolSwatch.secondaryHex, waterColor)
        Math3D.hexToRgb(poolSwatch.hex, waterDeep)
        GLES20.glUniform3fv(shaders.wColor, 1, waterColor, 0)
        GLES20.glUniform3fv(shaders.wDeepColor, 1, waterDeep, 0)
        GLES20.glUniform1f(shaders.wWaveAmp, 0.05f)
        GLES20.glUniform1f(shaders.wAlpha, 0.84f)
        Math3D.setTransform(waterModel, -26.5f, 0.04f, -1f, 0f, 0f, 0f, 15.0f, 1f, 21.8f)
        Matrix.multiplyMM(waterMvp, 0, rc.vpMatrix, 0, waterModel, 0)
        GLES20.glUniformMatrix4fv(shaders.wMvp, 1, false, waterMvp, 0)
        GLES20.glUniformMatrix4fv(shaders.wModel, 1, false, waterModel, 0)
        meshes.plane.draw(shaders.wPos, -1)

        GLES20.glDisable(GLES20.GL_BLEND)
    }
}
