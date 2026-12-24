package com.example.model

import android.content.Context

class PreferencesStore(context: Context) {
    private val prefs = context.getSharedPreferences("sheru_bhai_empire_prefs", Context.MODE_PRIVATE)

    fun loadMansion(): MansionConfig = MansionConfig(
        facadeIndex = prefs.getInt("m_facade", 0),
        interiorWallIndex = prefs.getInt("m_interior", 0),
        flooringIndex = prefs.getInt("m_floor", 0),
        furnitureIndex = prefs.getInt("m_furn", 0),
        lightingIndex = prefs.getInt("m_light", 0),
        poolTintIndex = prefs.getInt("m_pool", 0),
        rooftopIndex = prefs.getInt("m_roof", 0)
    )

    fun saveMansion(c: MansionConfig) {
        prefs.edit()
            .putInt("m_facade", c.facadeIndex)
            .putInt("m_interior", c.interiorWallIndex)
            .putInt("m_floor", c.flooringIndex)
            .putInt("m_furn", c.furnitureIndex)
            .putInt("m_light", c.lightingIndex)
            .putInt("m_pool", c.poolTintIndex)
            .putInt("m_roof", c.rooftopIndex)
            .apply()
    }

    fun loadBodyguards(): BodyguardConfig = BodyguardConfig(
        suitIndex = prefs.getInt("g_suit", 0),
        formationTightness = prefs.getFloat("g_tight", 1.0f),
        saluteEnabled = prefs.getBoolean("g_salute", true)
    )

    fun saveBodyguards(c: BodyguardConfig) {
        prefs.edit()
            .putInt("g_suit", c.suitIndex)
            .putFloat("g_tight", c.formationTightness)
            .putBoolean("g_salute", c.saluteEnabled)
            .apply()
    }

    fun loadCarCustomization(carId: Int): SupercarCustomization {
        val spec = GarageFleet.cars[carId.coerceIn(0, GarageFleet.cars.lastIndex)]
        return SupercarCustomization(
            paintIndex = prefs.getInt("car_${carId}_paint", spec.defaultPaintIndex),
            rimIndex = prefs.getInt("car_${carId}_rim", spec.defaultRimIndex),
            spoilerIndex = prefs.getInt("car_${carId}_spoiler", spec.defaultSpoilerIndex),
            interiorIndex = prefs.getInt("car_${carId}_int", spec.defaultInteriorIndex),
            headlightsOn = prefs.getBoolean("car_${carId}_hl", true)
        )
    }

    fun saveCarCustomization(carId: Int, c: SupercarCustomization) {
        prefs.edit()
            .putInt("car_${carId}_paint", c.paintIndex)
            .putInt("car_${carId}_rim", c.rimIndex)
            .putInt("car_${carId}_spoiler", c.spoilerIndex)
            .putInt("car_${carId}_int", c.interiorIndex)
            .putBoolean("car_${carId}_hl", c.headlightsOn)
            .apply()
    }

    fun loadGraphicsPreset(): GraphicsPreset {
        val name = prefs.getString("gfx_preset", GraphicsPreset.HIGH.name)
        return GraphicsPreset.entries.firstOrNull { it.name == name } ?: GraphicsPreset.HIGH
    }

    fun saveGraphicsPreset(p: GraphicsPreset) {
        prefs.edit().putString("gfx_preset", p.name).apply()
    }

    fun loadTimeMode(): TimeOfDayMode {
        val name = prefs.getString("tod_mode", TimeOfDayMode.GOLDEN.name)
        return TimeOfDayMode.entries.firstOrNull { it.name == name } ?: TimeOfDayMode.GOLDEN
    }

    fun saveTimeMode(m: TimeOfDayMode) {
        prefs.edit().putString("tod_mode", m.name).apply()
    }

    fun loadMuted(): Boolean = prefs.getBoolean("audio_muted", false)
    fun saveMuted(m: Boolean) { prefs.edit().putBoolean("audio_muted", m).apply() }
}
