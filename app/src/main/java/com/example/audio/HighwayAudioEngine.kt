package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class HighwayAudioEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050

    @Volatile
    var soundEnabled: Boolean = true

    fun playAirHorn() {
        if (!soundEnabled) return
        scope.launch {
            playDualTone(freqA = 340.0, freqB = 425.0, durationMs = 460, volume = 0.28, decay = 0.8)
        }
    }

    fun playCoinPickup() {
        if (!soundEnabled) return
        scope.launch {
            playDualTone(freqA = 880.0, freqB = 1320.0, durationMs = 130, volume = 0.20, decay = 5.5)
        }
    }

    fun playNearMiss() {
        if (!soundEnabled) return
        scope.launch {
            playDualTone(freqA = 560.0, freqB = 740.0, durationMs = 160, volume = 0.16, decay = 3.8)
        }
    }

    fun playImpact() {
        if (!soundEnabled) return
        scope.launch {
            playNoiseBurst(durationMs = 240, volume = 0.34)
        }
    }

    fun playUiClick() {
        if (!soundEnabled) return
        scope.launch {
            playDualTone(freqA = 620.0, freqB = 620.0, durationMs = 45, volume = 0.12, decay = 12.0)
        }
    }

    private fun playDualTone(
        freqA: Double,
        freqB: Double,
        durationMs: Int,
        volume: Double,
        decay: Double
    ) {
        val count = (sampleRate * durationMs) / 1000
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-decay * t) * (1.0 - (i.toDouble() / count) * 0.25)
            val wave = 0.55 * sin(2.0 * PI * freqA * t) + 0.45 * sin(2.0 * PI * freqB * t)
            samples[i] = (wave * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeBuffer(samples)
    }

    private fun playNoiseBurst(durationMs: Int, volume: Double) {
        val count = (sampleRate * durationMs) / 1000
        val samples = ShortArray(count)
        var seed = 1337L
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            seed = (seed * 1664525L + 1013904223L) and 0xFFFFFFFFL
            val noise = ((seed.toDouble() / 0xFFFFFFFFL) * 2.0 - 1.0)
            val thump = sin(2.0 * PI * (95.0 - 45.0 * t * 3.0) * t)
            val env = exp(-9.0 * t)
            samples[i] = ((0.55 * thump + 0.45 * noise) * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeBuffer(samples)
    }

    private fun writeBuffer(samples: ShortArray) {
        runCatching {
            val track = AudioTrack.Builder()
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
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(((samples.size * 1000L) / sampleRate) + 40L)
            track.release()
        }
    }
}
