package com.example.model

import kotlin.math.sqrt

data class Vec3(var x: Float = 0f, var y: Float = 0f, var z: Float = 0f) {
    fun distanceTo(other: Vec3): Float {
        val dx = x - other.x
        val dy = y - other.y
        val dz = z - other.z
        return sqrt(dx * dx + dy * dy + dz * dz)
    }

    fun distanceXZ(ox: Float, oz: Float): Float {
        val dx = x - ox
        val dz = z - oz
        return sqrt(dx * dx + dz * dz)
    }
}

enum class GraphicsPreset(val label: String, val drawDistance: Float, val detailScale: Float, val showReflections: Boolean, val cityBuildingStep: Int) {
    LOW("Low", 240f, 0.7f, false, 2),
    MEDIUM("Medium", 340f, 0.9f, true, 1),
    HIGH("High", 460f, 1.0f, true, 1),
    ULTRA("Ultra", 620f, 1.15f, true, 1)
}

enum class TimeOfDayMode(val label: String, val fixedHour: Float?) {
    AUTO("Auto Cycle", null),
    DAWN("Dawn", 6.5f),
    NOON("Sunlit Noon", 13.0f),
    GOLDEN("Golden Hour", 17.6f),
    MIDNIGHT("Midnight", 23.0f)
}

enum class PlayerMode {
    ON_FOOT,
    DRIVING_CAR,
    FLYING_HELI,
    JET_CABIN,
    JET_COCKPIT,
    FLYING_JET
}

enum class CarArchetype {
    HYPERCAR,
    V12_COUPE,
    SPEEDSTER,
    ELECTRIC_GT,
    TRACK_AERO,
    GRAND_TOURER,
    SUV_CRUISER,
    DRIFT_COUPE,
    RETRO_EXOTIC,
    FLAGSHIP_V16
}

enum class EngineAudioProfile {
    HYPER_V10,
    V12_SCREAM,
    SPYDER_V8,
    EV_TURBINE,
    TRACK_FLAT,
    GT_LUXURY,
    SUV_BASS,
    DRIFT_TURBO,
    RETRO_CARB,
    FLAGSHIP_V16
}

data class SwatchOption(
    val id: Int,
    val name: String,
    val hex: Long,
    val secondaryHex: Long = hex,
    val priceDisplay: String = "$0"
)

object LuxuryCatalog {
    val facades = listOf(
        SwatchOption(0, "Carrara Ivory", 0xFFEDE8DF, 0xFFD9CFB9, "$2.4M"),
        SwatchOption(1, "Obsidian Slate", 0xFF1F2630, 0xFF394352, "$3.1M"),
        SwatchOption(2, "Champagne Travertine", 0xFFD7BC8A, 0xFFAB8B54, "$4.2M"),
        SwatchOption(3, "Mediterranean Terracotta", 0xFFC67B5C, 0xFFE5C8B0, "$2.8M"),
        SwatchOption(4, "Royal Sapphire Glass", 0xFF1E3A5F, 0xFF6EA8DA, "$5.5M")
    )

    val interiorWalls = listOf(
        SwatchOption(0, "Warm Alabaster", 0xFFF2ECE1, 0xFFD8CCB4, "$850K"),
        SwatchOption(1, "Smoked Walnut", 0xFF4A3528, 0xFF7D5A44, "$1.2M"),
        SwatchOption(2, "Velvet Charcoal", 0xFF282D35, 0xFF535D6B, "$1.4M"),
        SwatchOption(3, "Gilded Cream", 0xFFEDE1C5, 0xFFCBA352, "$1.9M")
    )

    val floorings = listOf(
        SwatchOption(0, "Calacatta Gold Marble", 0xFFEAE5DC, 0xFFC5A467, "$1.1M"),
        SwatchOption(1, "Espresso Oak", 0xFF4B3222, 0xFF694832, "$780K"),
        SwatchOption(2, "Nero Marquina", 0xFF1B1D22, 0xFFE4E0D8, "$1.6M"),
        SwatchOption(3, "Sandstone Herringbone", 0xFFD5BE98, 0xFFA68B61, "$950K")
    )

    val furnitureSets = listOf(
        SwatchOption(0, "Minimal Ivory Lounge", 0xFFF4EFE6, 0xFFC9A255, "$620K"),
        SwatchOption(1, "Emerald Velvet Club", 0xFF1F5D4E, 0xFFE5C07B, "$890K"),
        SwatchOption(2, "Cognac Leather Salon", 0xFF8B4F2C, 0xFF2D2A28, "$1.1M"),
        SwatchOption(3, "Royal Obsidian Suite", 0xFF222731, 0xFFDDB76D, "$1.5M")
    )

    val lightingMoods = listOf(
        SwatchOption(0, "Warm Amber Glow", 0xFFFFCA7A, 0xFFFFA54D, "$340K"),
        SwatchOption(1, "Pure Gallery White", 0xFFF7FAFF, 0xFFD8E6FF, "$340K"),
        SwatchOption(2, "Miami Sunset", 0xFFFF7A6A, 0xFFFFC168, "$480K"),
        SwatchOption(3, "Ocean Cyan", 0xFF5BE7F5, 0xFF279EFF, "$520K")
    )

    val poolTints = listOf(
        SwatchOption(0, "Maldives Turquoise", 0xFF19BFC4, 0xFF70F2EA, "$450K"),
        SwatchOption(1, "Royal Sapphire", 0xFF1565C0, 0xFF5BB2FF, "$590K"),
        SwatchOption(2, "Emerald Lagoon", 0xFF129C76, 0xFF5EF0B7, "$640K"),
        SwatchOption(3, "Champagne Gold", 0xFFBEA055, 0xFFF7E29E, "$980K"),
        SwatchOption(4, "Midnight Neon", 0xFF0E4D72, 0xFF2EF2FF, "$760K")
    )

    val rooftopDecor = listOf(
        SwatchOption(0, "Pergola & Sky Bar", 0xFFDFC08A, 0xFF2B2E36, "$1.3M"),
        SwatchOption(1, "Zen Oasis Garden", 0xFF3E8C5B, 0xFFDCCBB0, "$1.1M"),
        SwatchOption(2, "Skyline Cinema Deck", 0xFF212B3D, 0xFFF5D082, "$1.8M"),
        SwatchOption(3, "Sunset Firepit Club", 0xFFFF823A, 0xFF42312B, "$1.4M")
    )

    val carPaints = listOf(
        SwatchOption(0, "Champagne Gold", 0xFFD6B16A, 0xFFF3DFAF, "$120K"),
        SwatchOption(1, "Obsidian Gloss", 0xFF171C24, 0xFF3C4757, "$95K"),
        SwatchOption(2, "Monaco Rosso", 0xFFC9252D, 0xFFFA5D55, "$140K"),
        SwatchOption(3, "Azure Pearl", 0xFF1967D2, 0xFF73B9FF, "$135K"),
        SwatchOption(4, "Emerald British", 0xFF0D5940, 0xFF2FA87C, "$150K"),
        SwatchOption(5, "Glacier White", 0xFFF1F4F8, 0xFFD2DBE6, "$85K"),
        SwatchOption(6, "Solar Orange", 0xFFE86A17, 0xFFFFB15A, "$160K"),
        SwatchOption(7, "Amethyst Noir", 0xFF52287A, 0xFF9F62D4, "$175K"),
        SwatchOption(8, "Titanium Silver", 0xFF9CA6B2, 0xFFDCE3EB, "$110K")
    )

    val rimStyles = listOf(
        SwatchOption(0, "Brushed Gold Forged", 0xFFD8B56C, 0xFF8C6B2E, "$45K"),
        SwatchOption(1, "Satin Graphite", 0xFF3B4048, 0xFF6B7482, "$38K"),
        SwatchOption(2, "Diamond Chrome", 0xFFDDE4EE, 0xFF95A2B3, "$52K"),
        SwatchOption(3, "Matte Bronze", 0xFF9A6C43, 0xFF593A1E, "$48K")
    )

    val spoilerStyles = listOf(
        SwatchOption(0, "Active Aero Wing", 0xFF22262E),
        SwatchOption(1, "GT Carbon High Wing", 0xFF15181E),
        SwatchOption(2, "Sleek Ducktail", 0xFF3A3F47),
        SwatchOption(3, "Clean Touring (None)", 0xFF8892A0)
    )

    val interiorTrims = listOf(
        SwatchOption(0, "Cognac Saddle", 0xFF995A33),
        SwatchOption(1, "Alabaster Ivory", 0xFFEDE6DA),
        SwatchOption(2, "Crimson Alcantara", 0xFF9E212B),
        SwatchOption(3, "Obsidian Carbon", 0xFF20252E)
    )

    val guardSuits = listOf(
        SwatchOption(0, "Midnight Black", 0xFF181C24, 0xFFE5C07B),
        SwatchOption(1, "Imperial Navy", 0xFF1A2A44, 0xFFEDE8DF),
        SwatchOption(2, "Savile Charcoal", 0xFF3A3F48, 0xFFC99A46),
        SwatchOption(3, "Ivory Resort", 0xFFEAE4D8, 0xFF22262E)
    )
}

data class MansionConfig(
    val facadeIndex: Int = 0,
    val interiorWallIndex: Int = 0,
    val flooringIndex: Int = 0,
    val furnitureIndex: Int = 0,
    val lightingIndex: Int = 0,
    val poolTintIndex: Int = 0,
    val rooftopIndex: Int = 0
)

data class BodyguardConfig(
    val suitIndex: Int = 0,
    val formationTightness: Float = 1.0f, // 0.8 tight, 1.0 standard, 1.3 wide
    val saluteEnabled: Boolean = true
)

data class SupercarCustomization(
    val paintIndex: Int,
    val rimIndex: Int,
    val spoilerIndex: Int,
    val interiorIndex: Int,
    val headlightsOn: Boolean = true
)

data class SupercarSpec(
    val id: Int,
    val name: String,
    val subtitle: String,
    val archetype: CarArchetype,
    val audioProfile: EngineAudioProfile,
    val maxSpeed: Float,
    val acceleration: Float,
    val handling: Float,
    val seatsAllGuards: Boolean,
    val defaultPaintIndex: Int,
    val defaultRimIndex: Int,
    val defaultSpoilerIndex: Int,
    val defaultInteriorIndex: Int,
    val length: Float,
    val width: Float,
    val height: Float
)

object GarageFleet {
    val cars: List<SupercarSpec> = listOf(
        SupercarSpec(0, "Apex Veyra", "Mid-Engine Hypercar", CarArchetype.HYPERCAR, EngineAudioProfile.HYPER_V10, 44f, 24f, 2.7f, false, 0, 0, 0, 0, 4.6f, 2.1f, 1.15f),
        SupercarSpec(1, "Sovereign V12", "V12 Berlinetta Coupe", CarArchetype.V12_COUPE, EngineAudioProfile.V12_SCREAM, 41f, 21f, 2.5f, false, 2, 2, 2, 1, 4.7f, 2.0f, 1.22f),
        SupercarSpec(2, "Solstice Spyder", "Roofless Speedster", CarArchetype.SPEEDSTER, EngineAudioProfile.SPYDER_V8, 39f, 22f, 2.8f, false, 5, 0, 3, 2, 4.5f, 2.05f, 1.04f),
        SupercarSpec(3, "Voltara GT", "Electric Hyper-GT", CarArchetype.ELECTRIC_GT, EngineAudioProfile.EV_TURBINE, 45f, 28f, 2.9f, true, 3, 1, 3, 1, 4.8f, 2.08f, 1.26f),
        SupercarSpec(4, "Valkyrie RS", "Track Aero Coupe", CarArchetype.TRACK_AERO, EngineAudioProfile.TRACK_FLAT, 43f, 25f, 3.2f, false, 6, 1, 1, 3, 4.65f, 2.15f, 1.12f),
        SupercarSpec(5, "Aurelia Coupe", "Luxury Grand Tourer", CarArchetype.GRAND_TOURER, EngineAudioProfile.GT_LUXURY, 37f, 18f, 2.3f, true, 4, 0, 3, 0, 4.95f, 2.02f, 1.32f),
        SupercarSpec(6, "Titan Apex", "SUV Hyper-Cruiser", CarArchetype.SUV_CRUISER, EngineAudioProfile.SUV_BASS, 35f, 17f, 2.0f, true, 1, 0, 3, 0, 5.1f, 2.25f, 1.88f),
        SupercarSpec(7, "Kuro Drift", "Drift Spec Coupe", CarArchetype.DRIFT_COUPE, EngineAudioProfile.DRIFT_TURBO, 38f, 23f, 3.35f, false, 7, 3, 2, 2, 4.5f, 2.18f, 1.22f),
        SupercarSpec(8, "Monza '78", "Classic Retro-Exotic", CarArchetype.RETRO_EXOTIC, EngineAudioProfile.RETRO_CARB, 34f, 16f, 2.2f, false, 8, 2, 3, 0, 4.45f, 1.96f, 1.14f),
        SupercarSpec(9, "Imperium XVI", "Flagship V16", CarArchetype.FLAGSHIP_V16, EngineAudioProfile.FLAGSHIP_V16, 48f, 27f, 2.65f, false, 1, 0, 0, 1, 5.05f, 2.18f, 1.18f)
    )
}

enum class MarkerType {
    MANSION,
    GARAGE,
    HELIPAD,
    AIRPORT,
    RUNWAY,
    SUPERCAR,
    HELI,
    JET,
    GUARD
}

data class MiniMapMarker(
    val label: String,
    val x: Float,
    val z: Float,
    val type: MarkerType
)

data class InteractPrompt(
    val label: String,
    val subLabel: String,
    val actionType: InteractAction
)

enum class InteractAction {
    NONE,
    BOARD_CAR,
    EXIT_CAR,
    BOARD_HELI,
    EXIT_HELI,
    BOARD_JET,
    EXIT_JET,
    JET_TOGGLE_VIEW,
    JET_TAKEOFF,
    JET_AUTOLAND,
    USE_ELEVATOR_UP,
    USE_ELEVATOR_DOWN,
    OPEN_MANSION_EDITOR,
    OPEN_GARAGE_EDITOR
}

data class HudSnapshot(
    val mode: PlayerMode = PlayerMode.ON_FOOT,
    val playerX: Float = 0f,
    val playerY: Float = 0f,
    val playerZ: Float = 0f,
    val headingDeg: Float = 0f,
    val speedKmh: Int = 0,
    val altitudeM: Int = 0,
    val activeCarIndex: Int = 0,
    val activeCarName: String = "Apex Veyra",
    val headlightsOn: Boolean = true,
    val isSprinting: Boolean = false,
    val rotorRpmPct: Int = 0,
    val jetFlightPhase: String = "Parked",
    val timeOfDayHour: Float = 17.4f,
    val fps: Int = 60,
    val interactPrompt: InteractPrompt? = null,
    val guardStatus: String = "Flanking Formation",
    val zoneName: String = "Cliffside Mansion",
    val markers: List<MiniMapMarker> = emptyList(),
    val purchaseBanner: String? = null
)
