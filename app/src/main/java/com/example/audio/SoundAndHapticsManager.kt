package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundAndHapticsManager(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var musicJob: Job? = null
    private var musicActive = false
    private var lastTapSoundMs = 0L

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val kvaSoundId: Int = runCatching {
        soundPool.load(context, R.raw.one_kva, 1)
    }.getOrDefault(0)

    fun playTap(
        soundEnabled: Boolean,
        vibrationEnabled: Boolean,
        customSoundKey: String? = null
    ) {
        if (vibrationEnabled) {
            vibrateShort(18L, 120)
        }
        if (soundEnabled) {
            if (customSoundKey == "kva" && kvaSoundId != 0) {
                soundPool.play(kvaSoundId, 1f, 1f, 1, 0, 1f)
                return
            }
            val now = System.currentTimeMillis()
            if (now - lastTapSoundMs < 48L) return
            lastTapSoundMs = now
            val pitch = 680.0 + (now % 5) * 45.0
            playTone(freqStart = pitch, freqEnd = pitch * 1.32, durationMs = 70, volume = 0.22f)
        }
    }

    fun playCustomSound(soundKey: String, soundEnabled: Boolean) {
        if (!soundEnabled) return
        if (soundKey == "kva" && kvaSoundId != 0) {
            soundPool.play(kvaSoundId, 1f, 1f, 1, 0, 1f)
        }
    }

    fun playSuccess(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (vibrationEnabled) {
            vibrateShort(35L, 180)
        }
        if (soundEnabled) {
            scope.launch {
                playToneSync(523.25, 587.33, 85, 0.24f)
                playToneSync(659.25, 783.99, 130, 0.26f)
            }
        }
    }

    fun playAchievement(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (vibrationEnabled) {
            vibrateShort(55L, 220)
        }
        if (soundEnabled) {
            scope.launch {
                playToneSync(523.25, 523.25, 80, 0.24f)
                playToneSync(659.25, 659.25, 80, 0.24f)
                playToneSync(783.99, 1046.50, 210, 0.28f)
            }
        }
    }

    fun setMusicEnabled(enabled: Boolean) {
        if (enabled == musicActive) return
        musicActive = enabled
        if (enabled) {
            startMusicLoop()
        } else {
            musicJob?.cancel()
            musicJob = null
        }
    }

    fun release() {
        musicActive = false
        musicJob?.cancel()
        musicJob = null
        runCatching { soundPool.release() }
    }

    private fun startMusicLoop() {
        musicJob?.cancel()
        musicJob = scope.launch {
            val sampleRate = 22050
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            // Soft relaxing pentatonic ambient melody
            val notes = doubleArrayOf(261.63, 293.66, 329.63, 392.00, 440.00, 392.00, 329.63, 293.66)
            val bassNotes = doubleArrayOf(130.81, 130.81, 146.83, 146.83, 164.81, 164.81, 130.81, 110.00)
            val noteSamples = (sampleRate * 0.55).toInt()
            val pcm = ShortArray(noteSamples)

            try {
                track.play()
                var idx = 0
                while (isActive && musicActive) {
                    val f = notes[idx % notes.size]
                    val bf = bassNotes[idx % bassNotes.size]
                    for (i in 0 until noteSamples) {
                        val t = i.toDouble() / sampleRate
                        val env = exp(-t * 4.2) * (1.0 - exp(-t * 45.0))
                        val padEnv = sin(PI * i / noteSamples)
                        val melody = sin(2.0 * PI * f * t) * 0.65 + sin(4.0 * PI * f * t) * 0.15
                        val bass = sin(2.0 * PI * bf * t) * 0.35
                        val sample = (melody * env + bass * padEnv) * 0.11
                        pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    track.write(pcm, 0, pcm.size)
                    idx++
                }
            } catch (_: Throwable) {
                // Ignore audio interruption cleanly
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    private fun playTone(freqStart: Double, freqEnd: Double, durationMs: Int, volume: Float) {
        scope.launch {
            playToneSync(freqStart, freqEnd, durationMs, volume)
        }
    }

    private fun playToneSync(freqStart: Double, freqEnd: Double, durationMs: Int, volume: Float) {
        runCatching {
            val sampleRate = 22050
            val count = (sampleRate * (durationMs / 1000.0)).toInt().coerceAtLeast(1)
            val pcm = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val p = i.toDouble() / count
                val freq = freqStart + (freqEnd - freqStart) * p
                phase += 2.0 * PI * freq / sampleRate
                val env = (1.0 - p) * (1.0 - exp(-p * 30.0))
                val s = sin(phase) * env * volume
                pcm[i] = (s * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(count * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep((durationMs + 20).toLong())
            track.stop()
            track.release()
        }
    }

    private fun vibrateShort(durationMs: Long, amplitude: Int) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(durationMs)
            }
        }
    }
}
