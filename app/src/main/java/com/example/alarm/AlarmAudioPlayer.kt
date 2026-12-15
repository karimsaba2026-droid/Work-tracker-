package com.example.alarm

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

interface AlarmSoundPlayer {
  fun startLoop()

  fun stop()
}

class AlarmAudioPlayer : AlarmSoundPlayer {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
  private var playbackJob: Job? = null
  private val sampleRate = 22050
  private val chimeSamples: ShortArray by lazy { buildChimeWaveform() }

  @Synchronized
  override fun startLoop() {
    if (playbackJob?.isActive == true) return
    playbackJob =
      scope.launch {
        while (isActive) {
          playSingleChime()
          delay(1400L)
        }
      }
  }

  @Synchronized
  override fun stop() {
    playbackJob?.cancel()
    playbackJob = null
  }

  private fun playSingleChime() {
    var track: AudioTrack? = null
    try {
      val bufferSizeBytes = chimeSamples.size * 2
      val attributes =
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_ALARM)
          .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
          .build()
      val format =
        AudioFormat.Builder()
          .setSampleRate(sampleRate)
          .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
          .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
          .build()

      track =
        AudioTrack.Builder()
          .setAudioAttributes(attributes)
          .setAudioFormat(format)
          .setBufferSizeInBytes(bufferSizeBytes)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()

      if (track.state == AudioTrack.STATE_INITIALIZED) {
        track.write(chimeSamples, 0, chimeSamples.size)
        track.play()
        val durationMs = (chimeSamples.size * 1000L) / sampleRate
        Thread.sleep(durationMs + 40L)
      }
    } catch (_: InterruptedException) {
      // Stopped cleanly
    } catch (_: Throwable) {
      // Ignore audio hardware issues on restricted devices/emulators
    } finally {
      try {
        track?.stop()
      } catch (_: Throwable) {}
      try {
        track?.release()
      } catch (_: Throwable) {}
    }
  }

  /**
   * Generates a crisp, pleasant 3-note ascending digital chime (C5 -> E5 -> G5)
   * with smooth fade-in and exponential decay so there are no clicks.
   */
  private fun buildChimeWaveform(): ShortArray {
    val notesHz = doubleArrayOf(523.25, 659.25, 783.99) // C5, E5, G5
    val noteSamples = (sampleRate * 0.24).toInt()
    val gapSamples = (sampleRate * 0.04).toInt()
    val totalSamples = notesHz.size * (noteSamples + gapSamples)
    val pcm = ShortArray(totalSamples)

    notesHz.forEachIndexed { noteIndex, freq ->
      val startOffset = noteIndex * (noteSamples + gapSamples)
      for (i in 0 until noteSamples) {
        val t = i.toDouble() / sampleRate
        val attack = (i.toDouble() / (sampleRate * 0.015)).coerceAtMost(1.0)
        val decay = exp(-6.5 * t)
        val fundamental = sin(2.0 * PI * freq * t)
        val harmonic = 0.28 * sin(2.0 * PI * (freq * 2.0) * t)
        val sample = (fundamental + harmonic) * attack * decay * 0.48
        pcm[startOffset + i] =
          (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
      }
    }
    return pcm
  }
}
