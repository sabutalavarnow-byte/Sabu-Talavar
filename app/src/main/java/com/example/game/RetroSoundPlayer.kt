package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

interface SoundEffects {
    fun playStart()
    fun playEat()
    fun playBonus()
    fun playClick()
    fun playGameOver()
    fun release()
}

class RetroSoundPlayer : SoundEffects {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun playStart() {
        playSequence(
            listOf(
                ToneNote(523.25, 65),
                ToneNote(659.25, 65),
                ToneNote(783.99, 110)
            )
        )
    }

    override fun playEat() {
        playSequence(
            listOf(
                ToneNote(880.0, 40),
                ToneNote(1318.5, 55)
            )
        )
    }

    override fun playBonus() {
        playSequence(
            listOf(
                ToneNote(783.99, 45),
                ToneNote(987.77, 45),
                ToneNote(1174.66, 55),
                ToneNote(1567.98, 90)
            )
        )
    }

    override fun playClick() {
        playSequence(listOf(ToneNote(580.0, 22)))
    }

    override fun playGameOver() {
        playSequence(
            listOf(
                ToneNote(523.25, 95),
                ToneNote(440.0, 95),
                ToneNote(349.23, 105),
                ToneNote(246.94, 210)
            )
        )
    }

    override fun release() {
        scope.cancel()
    }

    private fun playSequence(notes: List<ToneNote>) {
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
                if (totalSamples <= 0) return@runCatching

                val pcm = ShortArray(totalSamples)
                var offset = 0
                for (note in notes) {
                    val count = (sampleRate * note.durationMs) / 1000
                    for (i in 0 until count) {
                        val angle = 2.0 * PI * i * note.frequencyHz / sampleRate
                        // Retro Nokia piezo square-like wave with soft fade envelope
                        val square = if (sin(angle) >= 0.0) 1.0 else -1.0
                        val envelope = when {
                            i < 60 -> i / 60.0
                            i > count - 80 -> ((count - i).coerceAtLeast(0)) / 80.0
                            else -> 1.0
                        }
                        pcm[offset + i] = (square * envelope * 4200.0).toInt().toShort()
                    }
                    offset += count
                }

                val bufferBytes = pcm.size * 2
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(bufferBytes)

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
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = notes.sumOf { it.durationMs }.toLong() + 40L
                Thread.sleep(durationMs)
                track.stop()
                track.release()
            }
        }
    }

    private data class ToneNote(
        val frequencyHz: Double,
        val durationMs: Int
    )
}
