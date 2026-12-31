package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundAndHapticsManager(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val musicLock = Any()
    private var mediaPlayer: MediaPlayer? = null
    @Volatile
    private var musicActive = false
    private var lastTapSoundMs = 0L
    @Volatile
    private var lastSuccessSoundMs = 0L
    private val activeTones = java.util.concurrent.atomic.AtomicInteger(0)

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(6)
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

    private val clickSoundId: Int = runCatching {
        soundPool.load(context, R.raw.meme_click, 1)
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
            if (now - lastTapSoundMs < 55L) return
            lastTapSoundMs = now
            if (clickSoundId != 0) {
                val streamId = soundPool.play(clickSoundId, 0.95f, 0.95f, 1, 0, 1f)
                if (streamId != 0) return
            }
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
            val now = System.currentTimeMillis()
            if (now - lastSuccessSoundMs < 110L) return
            lastSuccessSoundMs = now
            if (activeTones.incrementAndGet() > 2) {
                activeTones.decrementAndGet()
                return
            }
            scope.launch {
                try {
                    playToneSync(523.25, 587.33, 85, 0.24f)
                    playToneSync(659.25, 783.99, 130, 0.26f)
                } finally {
                    activeTones.decrementAndGet()
                }
            }
        }
    }

    fun playAchievement(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (vibrationEnabled) {
            vibrateShort(55L, 220)
        }
        if (soundEnabled) {
            if (activeTones.incrementAndGet() > 3) {
                activeTones.decrementAndGet()
                return
            }
            scope.launch {
                try {
                    playToneSync(523.25, 523.25, 80, 0.24f)
                    playToneSync(659.25, 659.25, 80, 0.24f)
                    playToneSync(783.99, 1046.50, 210, 0.28f)
                } finally {
                    activeTones.decrementAndGet()
                }
            }
        }
    }

    fun setMusicEnabled(enabled: Boolean) {
        if (enabled == musicActive) return
        musicActive = enabled
        scope.launch {
            synchronized(musicLock) {
                if (enabled && musicActive) {
                    startOrResumeMusicLocked()
                } else {
                    pauseMusicLocked()
                }
            }
        }
    }

    fun release() {
        musicActive = false
        synchronized(musicLock) {
            runCatching {
                mediaPlayer?.let { player ->
                    if (player.isPlaying) {
                        player.stop()
                    }
                    player.release()
                }
            }
            mediaPlayer = null
        }
        runCatching { soundPool.release() }
    }

    private fun startOrResumeMusicLocked() {
        runCatching {
            val existing = mediaPlayer
            if (existing != null) {
                if (!existing.isPlaying) {
                    existing.start()
                }
                return@runCatching
            }
            val afd = context.resources.openRawResourceFd(R.raw.bg_music) ?: return@runCatching
            val player = MediaPlayer()
            try {
                player.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                player.isLooping = true
                player.setVolume(0.55f, 0.55f)
                player.prepare()
                if (musicActive) {
                    player.start()
                    mediaPlayer = player
                } else {
                    player.release()
                }
            } catch (t: Throwable) {
                runCatching { player.release() }
            } finally {
                runCatching { afd.close() }
            }
        }
    }

    private fun pauseMusicLocked() {
        runCatching {
            val player = mediaPlayer ?: return@runCatching
            if (player.isPlaying) {
                player.pause()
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
