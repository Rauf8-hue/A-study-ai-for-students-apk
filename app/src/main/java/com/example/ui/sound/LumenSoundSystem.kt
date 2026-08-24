package com.example.ui.sound

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.local.SecurePreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.sin

enum class SoundType {
    BUTTON_TAP,
    MODE_SWITCH,
    STUDY_MODE_ENTER,
    QUIZ_MODE_ENTER,
    QUIZ_CORRECT,
    QUIZ_WRONG,
    QUIZ_COMPLETED,
    GOAL_ACCOMPLISHED
}

class LumenSoundSystem(private val securePreferences: SecurePreferences) {

    private val scope = CoroutineScope(Dispatchers.Default)
    private val sampleRate = 44100

    fun play(type: SoundType) {
        if (!securePreferences.isSoundEffectsEnabled()) return

        scope.launch {
            try {
                val pcmData = when (type) {
                    SoundType.BUTTON_TAP -> generateSineWave(freq = 880.0, durationMs = 35, decay = true)
                    SoundType.MODE_SWITCH -> generateTonePair(freq1 = 587.33, freq2 = 880.0, durationMs = 50)
                    SoundType.STUDY_MODE_ENTER -> generateChord(listOf(523.25, 659.25, 783.99), durationMs = 120) // C Major chord
                    SoundType.QUIZ_MODE_ENTER -> generateTonePair(freq1 = 659.25, freq2 = 987.77, durationMs = 70) // E to B
                    SoundType.QUIZ_CORRECT -> generateArpeggio(listOf(587.33, 739.99, 880.0, 1174.66), noteDurationMs = 45) // D Major victory
                    SoundType.QUIZ_WRONG -> generateSineWave(freq = 220.0, durationMs = 120, decay = true) // Soft low buzz
                    SoundType.QUIZ_COMPLETED -> generateArpeggio(listOf(523.25, 659.25, 783.99, 1046.50), noteDurationMs = 60)
                    SoundType.GOAL_ACCOMPLISHED -> generateArpeggio(listOf(440.0, 554.37, 659.25, 880.0), noteDurationMs = 70)
                }

                playPcm(pcmData)
            } catch (_: Exception) {
                // Ignore audio errors gracefully
            }
        }
    }

    private fun generateSineWave(freq: Double, durationMs: Int, decay: Boolean = true): ShortArray {
        val numSamples = (sampleRate * durationMs / 1000.0).toInt()
        val buffer = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val envelope = if (decay) (1.0 - (i.toDouble() / numSamples)) else 1.0
            val sample = sin(2.0 * Math.PI * freq * t) * envelope * 0.35
            buffer[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return buffer
    }

    private fun generateTonePair(freq1: Double, freq2: Double, durationMs: Int): ShortArray {
        val halfSamples = (sampleRate * durationMs / 2000.0).toInt()
        val buffer = ShortArray(halfSamples * 2)
        for (i in 0 until halfSamples) {
            val t = i.toDouble() / sampleRate
            val env = 1.0 - (i.toDouble() / halfSamples) * 0.3
            buffer[i] = (sin(2.0 * Math.PI * freq1 * t) * env * 0.35 * Short.MAX_VALUE).toInt().toShort()
        }
        for (i in 0 until halfSamples) {
            val t = i.toDouble() / sampleRate
            val env = 1.0 - (i.toDouble() / halfSamples)
            buffer[halfSamples + i] = (sin(2.0 * Math.PI * freq2 * t) * env * 0.35 * Short.MAX_VALUE).toInt().toShort()
        }
        return buffer
    }

    private fun generateChord(freqs: List<Double>, durationMs: Int): ShortArray {
        val numSamples = (sampleRate * durationMs / 1000.0).toInt()
        val buffer = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val env = 1.0 - (i.toDouble() / numSamples)
            var sample = 0.0
            for (f in freqs) {
                sample += sin(2.0 * Math.PI * f * t)
            }
            sample = (sample / freqs.size) * env * 0.35
            buffer[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return buffer
    }

    private fun generateArpeggio(notes: List<Double>, noteDurationMs: Int): ShortArray {
        val noteSamples = (sampleRate * noteDurationMs / 1000.0).toInt()
        val buffer = ShortArray(noteSamples * notes.size)
        for ((idx, freq) in notes.withIndex()) {
            val offset = idx * noteSamples
            for (i in 0 until noteSamples) {
                val t = i.toDouble() / sampleRate
                val env = 1.0 - (i.toDouble() / noteSamples) * 0.5
                val sample = sin(2.0 * Math.PI * freq * t) * env * 0.35
                buffer[offset + i] = (sample * Short.MAX_VALUE).toInt().toShort()
            }
        }
        return buffer
    }

    private fun playPcm(buffer: ShortArray) {
        val audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
            .setBufferSizeInBytes(buffer.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        audioTrack.write(buffer, 0, buffer.size)
        audioTrack.play()
        // Release after finish
        scope.launch {
            kotlinx.coroutines.delay((buffer.size * 1000L / sampleRate) + 50)
            audioTrack.release()
        }
    }
}
