package com.example.engine

import android.opengl.GLES20
import com.example.model.GarageFleet
import com.example.model.GraphicsPreset
import com.example.model.LuxuryCatalog
import com.example.model.MansionConfig
import kotlin.math.sin

object WorldArchitecture {
    // Stylized-realistic downtown coastal skyscrapers (seeded deterministically)
    private data class TowerDef(val x: Float, val z: Float, val w: Float, val h: Float, val d: Float, val hex: Long, val hasCrown: Boolean)

    private val towers: List<TowerDef> = listOf(
        TowerDef(84f, -38f, 16f, 48f, 16f, 0xFF283E59, true),
        TowerDef(108f, -54f, 18f, 68f, 18f, 0xFF233349, true),
        TowerDef(138f, -44f, 20f, 82f, 18f, 0xFF31445E, true),
        TowerDef(86f, -6f, 18f, 54f, 16f, 0xFF3A495F, false),
        TowerDef(114f, 4f, 22f, 92f, 20f, 0xFF1F3047, true),
        TowerDef(148f, 8f, 18f, 62f, 18f, 0xFF35455C, false),
        TowerDef(88f, 32f, 16f, 42f, 16f, 0xFF475060, false),
        TowerDef(118f, 42f, 20f, 58f, 18f, 0xFF2A3B52, true),
        TowerDef(152f, 48f, 22f, 74f, 20f, 0xFF2D3E54, true),
        TowerDef(96f, 72f, 18f, 38f, 16f, 0xFF3E4C5E, false),
        TowerDef(128f, 80f, 22f, 52f, 18f, 0xFF26384E, false),
        TowerDef(168f, -20f, 24f, 66f, 22f, 0xFF334358, true),
        TowerDef(106f, -92f, 18f, 44f, 16f, 0xFF3B485A, false),
        TowerDef(142f, -88f, 22f, 56f, 18f, 0xFF293B52, true),
        TowerDef(176f, 34f, 18f, 46f, 18f, 0xFF415064, false)
    )

    private val palmCoords: List<Pair<Float, Float>> = listOf(
        Pair(-39f, -14f), Pair(-39f, 4f), Pair(-39f, 24f), Pair(-39f, 44f),
        Pair(36f, -18f), Pair(36f, 0f), Pair(36f, 36f), Pair(36f, 62f),
        Pair(42f, -40f), Pair(42f, -80f), Pair(42f, -120f), Pair(42f, -155f),
        Pair(68f, 20f), Pair(68f, -20f), Pair(68f, -60f), Pair(68f, -100f), Pair(68f, -140f),
        Pair(-22f, 36f), Pair(0f, 36f), Pair(22f, 36f), Pair(68f, 60f)
    )

    fun drawCoastalGroundAndRoads(rc: RenderContext, preset: GraphicsPreset) {
        // Coastal landmass terrace plateau
        rc.drawBox(68f, -0.6f, -105f, 226f, 1.2f, 540f, 0xFF2E4039, spec = 0.05f, shininess = 8f)
        // Warm sandy beachfront strip along ocean edge
        rc.drawBox(-49f, -0.75f, 0f, 14f, 1.0f, 320f, 0xFFE2CCA4, spec = 0.08f, shininess = 8f)
        // Stone coastal seawall & promenade
        rc.drawBox(-41f, -0.15f, -5f, 3.2f, 1.1f, 210f, 0xFFDCD3C2, spec = 0.15f)
        // Raised Mansion Estate marble courtyard deck
        rc.drawBox(0f, -0.08f, 2f, 78f, 0.2f, 66f, 0xFFDED8CC, spec = 0.35f, shininess = 40f)
        // Mansion driveway connector to Coastal Highway
        rc.drawBox(22f, -0.05f, 37.5f, 58f, 0.14f, 10.5f, 0xFF2B2F37, spec = 0.2f)

        // Coastal Highway (North-South connecting Mansion to Metropolis & Private Airport)
        rc.drawBox(55f, -0.04f, -75f, 18f, 0.14f, 410f, 0xFF23272F, spec = 0.22f, shininess = 20f)
        // Golden highway center divider & lane dashes
        rc.drawBox(55f, 0.05f, -75f, 0.32f, 0.04f, 400f, 0xFFE2B862, emissive = 0.25f)
        val dashStep = if (preset == GraphicsPreset.LOW) 24 else 14
        var dz = -240
        while (dz <= 110) {
            rc.drawBox(50.2f, 0.05f, dz.toFloat(), 0.22f, 0.04f, 5.2f, 0xFFF2F0EA)
            rc.drawBox(59.8f, 0.05f, dz.toFloat(), 0.22f, 0.04f, 5.2f, 0xFFF2F0EA)
            dz += dashStep
        }

        // Sidewalks & boulevard street lamps
        rc.drawBox(44.8f, 0.08f, -40f, 2.2f, 0.24f, 280f, 0xFFC5BFB3)
        rc.drawBox(65.2f, 0.08f, -40f, 2.2f, 0.24f, 280f, 0xFFC5BFB3)
        if (preset != GraphicsPreset.LOW) {
            var lz = -160f
            while (lz <= 80f) {
                if (rc.camZ - lz < preset.drawDistance && lz - rc.camZ < preset.drawDistance) {
                    rc.drawBox(44.5f, 3.6f, lz, 0.22f, 7.2f, 0.22f, 0xFF1F2630)
                    rc.drawBox(45.5f, 7.1f, lz, 1.8f, 0.16f, 0.22f, 0xFF1F2630)
                    rc.drawSphere(46.2f, 6.9f, lz, 0.48f, 0.28f, 0.48f, 0xFFFFDF9B, emissive = 0.65f + rc.nightFactor * 0.35f)
                }
                lz += 30f
            }
        }
    }

    fun drawMansionHub(rc: RenderContext, cfg: MansionConfig, elevatorY: Float) {
        val facade = LuxuryCatalog.facades[cfg.facadeIndex.coerceIn(0, LuxuryCatalog.facades.lastIndex)]
        val interior = LuxuryCatalog.interiorWalls[cfg.interiorWallIndex.coerceIn(0, LuxuryCatalog.interiorWalls.lastIndex)]
        val floor = LuxuryCatalog.floorings[cfg.flooringIndex.coerceIn(0, LuxuryCatalog.floorings.lastIndex)]
        val furn = LuxuryCatalog.furnitureSets[cfg.furnitureIndex.coerceIn(0, LuxuryCatalog.furnitureSets.lastIndex)]
        val light = LuxuryCatalog.lightingMoods[cfg.lightingIndex.coerceIn(0, LuxuryCatalog.lightingMoods.lastIndex)]
        val roof = LuxuryCatalog.rooftopDecor[cfg.rooftopIndex.coerceIn(0, LuxuryCatalog.rooftopDecor.lastIndex)]

        val lightBoost = 0.55f + rc.nightFactor * 0.45f

        // Ground Floor Luxury Flooring Slab
        rc.drawBox(-3f, 0.06f, -6f, 32f, 0.18f, 22f, floor.hex, spec = 0.55f, shininess = 64f)
        // Interior Feature Wall (visible through glass!)
        rc.drawBox(-3f, 2.7f, -15.6f, 30f, 5.2f, 0.8f, interior.hex, spec = 0.2f)
        rc.drawBox(-17.6f, 2.7f, -6f, 0.8f, 5.2f, 20f, interior.hex, spec = 0.2f)

        // Ground Floor Facade Columns & Cantilevered Slab
        for (cx in floatArrayOf(-17f, -8f, 1f, 11f)) {
            rc.drawBox(cx, 2.7f, 3.8f, 1.3f, 5.2f, 1.3f, facade.hex, spec = 0.42f, shininess = 48f)
        }
        // Subtle architectural accent trim
        rc.drawBox(-3f, 5.2f, -6f, 34f, 0.65f, 24f, facade.hex, spec = 0.45f, shininess = 56f)
        rc.drawBox(-3f, 5.55f, 6.0f, 34.2f, 0.14f, 0.2f, facade.secondaryHex, spec = 0.85f)

        // Ground Floor Ambient Lighting Mood Cove Strips
        rc.drawBox(-3f, 4.82f, 3.2f, 28f, 0.16f, 0.28f, light.hex, emissive = lightBoost)
        rc.drawBox(-3f, 4.82f, -14.2f, 28f, 0.16f, 0.28f, light.hex, emissive = lightBoost)

        // Furniture Set inside Grand Lobby
        rc.drawBox(-8f, 0.65f, -6f, 5.6f, 0.82f, 2.2f, furn.hex, spec = 0.2f)
        rc.drawBox(-8f, 0.95f, -7.0f, 5.6f, 0.72f, 0.5f, furn.hex, spec = 0.2f)
        rc.drawBox(-11.2f, 0.65f, -4.4f, 1.8f, 0.82f, 3.6f, furn.hex, spec = 0.2f)
        // Designer Coffee Table + Gold Rug Trim
        rc.drawBox(-7.8f, 0.42f, -3.2f, 3.4f, 0.42f, 1.6f, furn.secondaryHex, spec = 0.8f, shininess = 80f)
        rc.drawBox(-8f, 0.18f, -4.2f, 8.6f, 0.04f, 6.2f, floor.secondaryHex, spec = 0.15f)
        // Sculptural golden chandelier centerpiece
        rc.drawCylinder(-3f, 4.2f, -5.5f, 2.4f, 0.28f, 2.4f, light.hex, emissive = 0.9f)

        // Second Floor Penthouse Level
        rc.drawBox(-3f, 7.8f, -15.6f, 30f, 4.8f, 0.8f, interior.hex, spec = 0.2f)
        rc.drawBox(4f, 7.8f, -6f, 15f, 4.8f, 18f, facade.hex, spec = 0.4f, shininess = 40f, alpha = 1f)
        // Penthouse glass front balcony panels
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        rc.drawBox(-3f, 2.65f, 3.8f, 28f, 4.9f, 0.18f, 0xFF8CC4E6, spec = 1.0f, shininess = 128f, alpha = 0.24f, rim = 0.85f)
        rc.drawBox(-9.5f, 6.15f, 5.8f, 16f, 1.1f, 0.14f, 0xFF9ED4F0, spec = 1.0f, alpha = 0.34f, rim = 0.8f)
        rc.drawBox(-3f, 10.95f, 4.1f, 31f, 1.05f, 0.14f, 0xFF9ED4F0, spec = 1.0f, alpha = 0.32f, rim = 0.8f)
        GLES20.glDisable(GLES20.GL_BLEND)

        // Penthouse Roofline / Rooftop Deck (y = 10.4)
        rc.drawBox(-3f, 10.22f, -6f, 34f, 0.42f, 24f, facade.hex, spec = 0.42f, shininess = 50f)
        rc.drawBox(-3f, 10.0f, 5.8f, 34.2f, 0.18f, 0.28f, light.hex, emissive = lightBoost)

        // Grand Exterior Staircase connecting Ground (y=0) to Rooftop (y=10.4)
        for (i in 0..14) {
            val t = i / 14f
            val sy = t * WorldSimulation.HELIPAD_DECK_Y
            val sz = 3.0f - t * 16.0f
            rc.drawBox(14.2f, sy + 0.18f, sz, 3.2f, 0.36f, 1.28f, floor.hex, spec = 0.4f)
            rc.drawBox(15.7f, sy + 0.72f, sz, 0.12f, 0.9f, 1.1f, facade.secondaryHex, spec = 0.8f)
        }

        // Glass Elevator Shaft & Animated Cab
        rc.drawBox(WorldSimulation.ELEVATOR_X, 5.4f, WorldSimulation.ELEVATOR_Z, 2.8f, 10.8f, 2.8f, 0xFF1A2636, spec = 0.7f, alpha = 1f)
        rc.drawBox(WorldSimulation.ELEVATOR_X - 1.32f, 5.4f, WorldSimulation.ELEVATOR_Z + 1.32f, 0.16f, 11.0f, 0.16f, 0xFFE5C07B, spec = 0.9f)
        rc.drawBox(WorldSimulation.ELEVATOR_X + 1.32f, 5.4f, WorldSimulation.ELEVATOR_Z + 1.32f, 0.16f, 11.0f, 0.16f, 0xFFE5C07B, spec = 0.9f)
        // Moving luxury cab with warm glow
        rc.drawBox(WorldSimulation.ELEVATOR_X, elevatorY + 1.4f, WorldSimulation.ELEVATOR_Z + 0.15f, 2.4f, 2.6f, 2.4f, light.hex, emissive = 0.65f, spec = 0.6f)

        // Lit H-Marked Rooftop Helipad
        rc.drawCylinder(-3f, 10.46f, -6f, 13.8f, 0.14f, 13.8f, 0xFF232830, spec = 0.25f)
        rc.drawCylinder(-3f, 10.50f, -6f, 12.2f, 0.10f, 12.2f, 0xFFE5C07B, emissive = 0.35f)
        rc.drawCylinder(-3f, 10.52f, -6f, 11.3f, 0.10f, 11.3f, 0xFF252A33, spec = 0.25f)
        // Crisp Gold H Mark
        rc.drawBox(-4.6f, 10.59f, -6f, 0.75f, 0.06f, 4.6f, 0xFFF2CC72, emissive = 0.6f)
        rc.drawBox(-1.4f, 10.59f, -6f, 0.75f, 0.06f, 4.6f, 0xFFF2CC72, emissive = 0.6f)
        rc.drawBox(-3f, 10.59f, -6f, 3.6f, 0.06f, 0.78f, 0xFFF2CC72, emissive = 0.6f)
        // Perimeter Helipad Beacon Lights
        val pulse = 0.55f + 0.45f * sin(rc.timeSec * 4.5f)
        for (i in 0 until 8) {
            val a = i * (Math.PI.toFloat() * 2f / 8f)
            val bx = -3f + kotlin.math.cos(a) * 6.95f
            val bz = -6f + sin(a) * 6.95f
            rc.drawSphere(bx, 10.68f, bz, 0.32f, 0.22f, 0.32f, if (i % 2 == 0) 0xFFFFD575 else 0xFF3BF2C4, emissive = pulse)
        }

        // Customizable Rooftop Lounge Decor (East side of roof)
        when (cfg.rooftopIndex) {
            0 -> { // Pergola & Sky Bar
                rc.drawBox(8.5f, 12.2f, -10.5f, 5.4f, 3.2f, 5.4f, roof.secondaryHex, spec = 0.5f)
                rc.drawBox(8.5f, 13.8f, -10.5f, 6.2f, 0.25f, 6.2f, roof.hex, spec = 0.7f)
                rc.drawBox(8.5f, 10.95f, -7.2f, 4.8f, 1.0f, 1.2f, roof.hex, emissive = 0.15f)
            }
            1 -> { // Zen Oasis Garden
                rc.drawBox(8.5f, 10.65f, -10.5f, 6.2f, 0.4f, 6.2f, 0xFF3B8F5B)
                for (dx in floatArrayOf(6.8f, 10.2f)) {
                    rc.drawSphere(dx, 11.4f, -11.5f, 1.6f, 1.2f, 1.6f, 0xFF2D7D4E)
                }
                rc.drawBox(8.5f, 10.75f, -8.5f, 4.5f, 0.3f, 2.2f, roof.secondaryHex)
            }
            2 -> { // Skyline Cinema Deck
                rc.drawBox(8.5f, 12.5f, -13.5f, 7.2f, 3.8f, 0.35f, 0xFF141820)
                rc.drawBox(8.5f, 12.5f, -13.28f, 6.6f, 3.2f, 0.08f, roof.secondaryHex, emissive = 0.8f)
                rc.drawBox(8.5f, 10.85f, -8.2f, 5.6f, 0.8f, 1.8f, roof.hex)
            }
            else -> { // Sunset Firepit Club
                rc.drawCylinder(8.5f, 10.75f, -10.2f, 2.2f, 0.55f, 2.2f, 0xFF2B2E36)
                rc.drawSphere(8.5f, 11.15f, -10.2f, 1.1f, 0.85f, 1.1f, 0xFFFF8638, emissive = 0.95f)
                rc.drawBox(8.5f, 10.8f, -7.2f, 5.2f, 0.72f, 1.4f, roof.secondaryHex)
            }
        }

        // Infinity Pool Marble Coping & Loungers (water surface drawn in transparent water pass!)
        rc.drawBox(-26.5f, -0.15f, -1f, 17.5f, 0.5f, 24.5f, facade.hex, spec = 0.4f)
        rc.drawBox(-26.5f, -0.7f, -1f, 15.2f, 0.4f, 22.0f, 0xFF0A4D58, emissive = 0.15f)
        // Underwater glow rim strips
        rc.drawBox(-19.2f, -0.2f, -1f, 0.25f, 0.25f, 21.5f, light.hex, emissive = 0.85f)
        // Poolside Sun Loungers
        for (i in 0..3) {
            val lz = -8.5f + i * 4.8f
            rc.drawBox(-17.8f, 0.35f, lz, 2.1f, 0.28f, 1.0f, furn.hex, spec = 0.25f)
            rc.drawBox(-16.95f, 0.62f, lz, 0.65f, 0.34f, 0.98f, furn.hex, rollDeg = 28f)
        }
    }

    fun drawShowcaseGarage(rc: RenderContext, cfg: MansionConfig) {
        val facade = LuxuryCatalog.facades[cfg.facadeIndex.coerceIn(0, LuxuryCatalog.facades.lastIndex)]
        val light = LuxuryCatalog.lightingMoods[cfg.lightingIndex.coerceIn(0, LuxuryCatalog.lightingMoods.lastIndex)]
        val floor = LuxuryCatalog.floorings[cfg.flooringIndex.coerceIn(0, LuxuryCatalog.floorings.lastIndex)]

        // Sleek dark reflective showroom floor
        rc.drawBox(0f, 0.03f, 23.2f, 70f, 0.08f, 15.2f, 0xFF1A2029, spec = 0.72f, shininess = 80f)
        // Back wall & roof overhang
        rc.drawBox(0f, 3.0f, 15.8f, 70f, 6.0f, 0.65f, facade.hex, spec = 0.35f)
        rc.drawBox(0f, 6.1f, 23.2f, 72f, 0.55f, 16.4f, facade.hex, spec = 0.45f)
        // Ceiling showroom light strips illuminating all 10 supercars
        for (i in 0..4) {
            val lx = -24f + i * 12f
            rc.drawBox(lx, 5.75f, 20.5f, 5.2f, 0.12f, 0.32f, light.hex, emissive = 0.92f)
            rc.drawBox(lx, 5.75f, 26.2f, 5.2f, 0.12f, 0.32f, light.hex, emissive = 0.92f)
            // Subtle glowing plinth outline rings under bays
            rc.drawBox(lx, 0.08f, 20.5f, 3.8f, 0.03f, 6.2f, floor.secondaryHex, spec = 0.8f)
            rc.drawBox(lx, 0.08f, 26.2f, 3.8f, 0.03f, 6.2f, floor.secondaryHex, spec = 0.8f)
        }
        // Corner & divider slim steel pillars
        for (px in floatArrayOf(-34.6f, -18f, 18f, 34.6f)) {
            rc.drawBox(px, 3.0f, 30.6f, 0.55f, 6.0f, 0.55f, 0xFF1A1F28, spec = 0.8f)
        }
        // Gold showcase fascia trim
        rc.drawBox(0f, 6.38f, 31.3f, 72.2f, 0.18f, 0.2f, 0xFFE5C07B, spec = 0.95f)

        // Transparent glass side/front panels with central drive-out opening!
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        rc.drawBox(-26.3f, 3.0f, 30.6f, 16.0f, 5.8f, 0.14f, 0xFF9AD4F5, spec = 1.0f, alpha = 0.22f, rim = 0.85f)
        rc.drawBox(26.3f, 3.0f, 30.6f, 16.0f, 5.8f, 0.14f, 0xFF9AD4F5, spec = 1.0f, alpha = 0.22f, rim = 0.85f)
        rc.drawBox(-34.6f, 3.0f, 23.2f, 0.14f, 5.8f, 14.8f, 0xFF9AD4F5, spec = 1.0f, alpha = 0.24f, rim = 0.85f)
        rc.drawBox(34.6f, 3.0f, 23.2f, 0.14f, 5.8f, 14.8f, 0xFF9AD4F5, spec = 1.0f, alpha = 0.24f, rim = 0.85f)
        GLES20.glDisable(GLES20.GL_BLEND)
    }

    fun drawPrivateAirport(rc: RenderContext) {
        // Security Gatehouse & Glowing Barrier Arm
        rc.drawBox(44f, 2.1f, -172f, 4.2f, 4.2f, 3.6f, 0xFF232C3B, spec = 0.4f)
        rc.drawBox(44f, 4.35f, -172f, 4.8f, 0.35f, 4.2f, 0xFFE5C07B, spec = 0.85f)
        rc.drawBox(55f, 3.4f, -172f, 18.0f, 0.26f, 0.26f, 0xFFE5C07B, emissive = 0.35f)
        rc.drawBox(64f, 1.8f, -172f, 0.55f, 3.6f, 0.55f, 0xFF1F2734)

        // Concrete Private Airport Tarmac Apron
        rc.drawBox(26f, -0.02f, -218f, 78f, 0.12f, 68f, 0xFF343B46, spec = 0.18f)

        // Long Asphalt Runway extending North (-Z)
        rc.drawBox(WorldSimulation.RUNWAY_X, -0.01f, -295f, 22f, 0.12f, 185f, 0xFF1B1E24, spec = 0.2f)
        // Threshold Zebra Stripes
        for (i in -3..3) {
            rc.drawBox(WorldSimulation.RUNWAY_X + i * 2.5f, 0.06f, -210f, 1.2f, 0.04f, 6.2f, 0xFFF2EFE8)
        }
        // Centerline dashes & glowing runway edge lights
        var rz = -225f
        while (rz >= -380f) {
            rc.drawBox(WorldSimulation.RUNWAY_X, 0.06f, rz, 0.55f, 0.04f, 7.0f, 0xFFF2EFE8)
            val edgeCol = if (rz > -245f) 0xFF2FF08A else 0xFFFFCA68
            rc.drawSphere(WorldSimulation.RUNWAY_X - 10.6f, 0.32f, rz, 0.42f, 0.32f, 0.42f, edgeCol, emissive = 0.92f)
            rc.drawSphere(WorldSimulation.RUNWAY_X + 10.6f, 0.32f, rz, 0.42f, 0.32f, 0.42f, edgeCol, emissive = 0.92f)
            rz -= 18f
        }

        // Open-Span Luxury Hangar
        rc.drawBox(-6f, 5.2f, -218f, 2.2f, 10.4f, 28f, 0xFF26303F, spec = 0.5f)
        rc.drawBox(-18f, 5.2f, -204.5f, 26f, 10.4f, 1.8f, 0xFF26303F, spec = 0.5f)
        rc.drawBox(-18f, 5.2f, -231.5f, 26f, 10.4f, 1.8f, 0xFF26303F, spec = 0.5f)
        rc.drawBox(-18f, 10.6f, -218f, 28f, 0.9f, 29f, 0xFF1D2430, spec = 0.65f)
        rc.drawBox(-5f, 11.1f, -218f, 0.5f, 0.3f, 29.2f, 0xFFE5C07B, emissive = 0.45f)

        // Secondary Airport Helipad
        rc.drawCylinder(48f, 0.08f, -206f, 10.5f, 0.14f, 10.5f, 0xFF232830)
        rc.drawCylinder(48f, 0.12f, -206f, 9.2f, 0.1f, 9.2f, 0xFFE5C07B, emissive = 0.25f)
        rc.drawCylinder(48f, 0.14f, -206f, 8.4f, 0.1f, 8.4f, 0xFF252A33)
    }

    fun drawCitySkyline(rc: RenderContext, preset: GraphicsPreset) {
        val step = preset.cityBuildingStep
        for (i in towers.indices step step) {
            val t = towers[i]
            val dist = kotlin.math.abs(rc.camX - t.x) + kotlin.math.abs(rc.camZ - t.z)
            if (dist > preset.drawDistance * 1.45f) continue
            rc.drawBox(t.x, t.h * 0.5f, t.z, t.w, t.h, t.d, t.hex, spec = 0.68f, shininess = 84f, rim = 0.5f, windowGrid = 1.0f)
            if (t.hasCrown) {
                rc.drawBox(t.x, t.h + 2.4f, t.z, t.w * 0.68f, 4.8f, t.d * 0.68f, 0xFF1B2738, spec = 0.8f)
                rc.drawBox(t.x, t.h + 5.0f, t.z, t.w * 0.72f, 0.35f, t.d * 0.72f, 0xFFE5C07B, emissive = 0.55f + rc.nightFactor * 0.45f)
                rc.drawCylinder(t.x, t.h + 8.5f, t.z, 0.25f, 7f, 0.25f, 0xFF9EA8B5)
                rc.drawSphere(t.x, t.h + 12.2f, t.z, 0.65f, 0.65f, 0.65f, 0xFFFF3038, emissive = 0.9f)
            }
        }
    }

    fun drawPalmTreesAndYachts(rc: RenderContext, preset: GraphicsPreset) {
        val treeLimit = if (preset == GraphicsPreset.LOW) 10 else palmCoords.size
        for (i in 0 until treeLimit) {
            val (px, pz) = palmCoords[i]
            val sway = sin(rc.timeSec * 1.4f + i) * 0.12f
            rc.drawCylinder(px, 3.2f, pz, 0.42f, 6.4f, 0.42f, 0xFF6B4C35, spec = 0.08f)
            // Sculpted palm fronds crown
            for (f in 0..3) {
                val yaw = f * 90f + 22f
                rc.drawBox(px + sway, 6.5f, pz, 4.4f, 0.22f, 1.15f, 0xFF2F7D4C, yawDeg = yaw, pitchDeg = 18f, spec = 0.12f)
            }
        }

        // Bobbing luxury yachts out on the turquoise coastal bay!
        val yachtSpots = listOf(Pair(-78f, -16f), Pair(-96f, 38f), Pair(-74f, 88f))
        for ((idx, spot) in yachtSpots.withIndex()) {
            val bobY = -0.82f + sin(rc.timeSec * 1.3f + idx * 1.7f) * 0.16f
            val (yx, yz) = spot
            rc.drawBox(yx, bobY, yz, 4.6f, 1.4f, 15.2f, 0xFFF4F1EB, yawDeg = idx * 24f - 18f, spec = 0.85f)
            rc.drawBox(yx, bobY + 1.25f, yz - 0.8f, 3.4f, 1.35f, 7.2f, 0xFFF4F1EB, yawDeg = idx * 24f - 18f, spec = 0.85f)
            rc.drawBox(yx, bobY + 1.35f, yz + 1.2f, 3.1f, 0.55f, 3.6f, 0xFF14273C, yawDeg = idx * 24f - 18f, spec = 1.0f, emissive = rc.nightFactor * 0.3f)
            rc.drawBox(yx, bobY + 0.72f, yz, 4.7f, 0.18f, 15.3f, 0xFFD9B266, yawDeg = idx * 24f - 18f, emissive = 0.2f)
        }
    }
}
