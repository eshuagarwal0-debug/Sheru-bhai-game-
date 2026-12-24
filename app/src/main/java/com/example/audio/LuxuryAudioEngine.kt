package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.engine.WorldSimulation
import com.example.model.EngineAudioProfile
import com.example.model.GarageFleet
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.sin

class LuxuryAudioEngine(private val sim: WorldSimulation) {
    @Volatile private var running = false
    @Volatile private var muted = false
    @Volatile private var chimeTimer = 0f
    @Volatile private var hornTimer = 0f
    private var worker: Thread? = null

    fun setMuted(value: Boolean) {
        muted = value
    }

    fun playLuxuryChime() {
        chimeTimer = 0.28f
    }

    fun triggerHorn() {
        hornTimer = 0.38f
    }

    fun start() {
        if (running) return
        running = true
        worker = thread(name = "SheruAudioSynth", isDaemon = true) {
            val sampleRate = 22050
            val bufSamples = 1024
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(bufSamples * 2)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Throwable) {
                return@thread
            }

            val pcm = ShortArray(bufSamples)
            var p1 = 0.0
            var p2 = 0.0
            var pRotor = 0.0
            var pJet = 0.0
            var pChime = 0.0
            var pHorn = 0.0
            var rng = 1234567

            try {
                track.play()
                val invSr = 1.0 / sampleRate
                while (running) {
                    val isMuted = muted
                    val carActive = sim.audioCarActive
                    val rpm = sim.audioCarRpm.toDouble()
                    val heliRpm = sim.audioHeliRpm.toDouble()
                    val jetThrust = sim.audioJetThrust.toDouble()
                    val profile = GarageFleet.cars.getOrElse(sim.activeCarIndex) { GarageFleet.cars[0] }.audioProfile

                    val baseHz = when (profile) {
                        EngineAudioProfile.EV_TURBINE -> 140.0 + rpm * 420.0
                        EngineAudioProfile.V12_SCREAM -> 72.0 + rpm * 210.0
                        EngineAudioProfile.FLAGSHIP_V16 -> 58.0 + rpm * 165.0
                        EngineAudioProfile.SUV_BASS -> 46.0 + rpm * 110.0
                        EngineAudioProfile.HYPER_V10 -> 68.0 + rpm * 190.0
                        else -> 60.0 + rpm * 160.0
                    }

                    for (i in 0 until bufSamples) {
                        var sample = 0.0
                        if (!isMuted) {
                            // Supercar engine audio
                            if (carActive) {
                                p1 += 2.0 * PI * baseHz * invSr
                                p2 += 2.0 * PI * (baseHz * 2.01) * invSr
                                val evMix = if (profile == EngineAudioProfile.EV_TURBINE) 0.14 else 0.0
                                val eng = if (evMix > 0.0) {
                                    (sin(p1) * 0.6 + sin(p2) * 0.4) * (0.05 + rpm * 0.11)
                                } else {
                                    (sin(p1) * 0.55 + sin(p2) * 0.35 + sin(p1 * 3.0) * 0.12) * (0.07 + rpm * 0.14)
                                }
                                sample += eng
                            }

                            // Helicopter blade thump & turbine whine
                            if (heliRpm > 0.05) {
                                val bladeHz = 6.0 + heliRpm * 14.0
                                pRotor += 2.0 * PI * bladeHz * invSr
                                rng = rng * 1103515245 + 12345
                                val noise = ((rng ushr 16) and 0x7FFF) / 16384.0 - 1.0
                                val envelope = (sin(pRotor) * 0.5 + 0.5)
                                sample += (noise * envelope * 0.14 + sin(pRotor * 8.0) * 0.03) * heliRpm
                            }

                            // Private Jet turbofan whoosh
                            if (jetThrust > 0.05) {
                                pJet += 2.0 * PI * (180.0 + jetThrust * 240.0) * invSr
                                rng = rng * 1103515245 + 12345
                                val noise = ((rng ushr 16) and 0x7FFF) / 16384.0 - 1.0
                                sample += (noise * 0.09 + sin(pJet) * 0.06) * jetThrust
                            }

                            // Dual-tone luxury car horn
                            if (hornTimer > 0f || sim.hornPressed) {
                                pHorn += 2.0 * PI * 420.0 * invSr
                                sample += (sin(pHorn) * 0.55 + sin(pHorn * 1.26) * 0.45) * 0.22
                                if (hornTimer > 0f) hornTimer -= invSr.toFloat()
                            }

                            // Golden purchase confirmation chime
                            if (chimeTimer > 0f) {
                                val freq = if (chimeTimer > 0.14f) 880.0 else 1318.5
                                pChime += 2.0 * PI * freq * invSr
                                sample += sin(pChime) * 0.18 * (chimeTimer / 0.28f)
                                chimeTimer -= invSr.toFloat()
                            }
                        }

                        pcm[i] = (sample.coerceIn(-0.95, 0.95) * 32000.0).toInt().toShort()
                    }
                    track.write(pcm, 0, bufSamples)
                }
            } catch (_: Throwable) {
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    fun stop() {
        running = false
        worker = null
    }
}
