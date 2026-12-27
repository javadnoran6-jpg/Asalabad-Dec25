package com.example.util

import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log

/**
 * Lightweight real Android sound effect synthesizer using ToneGenerator (no extra permissions or bloated assets).
 */
class SoundManager {
    @Volatile
    var enabled: Boolean = true

    private val toneGen: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 65)
    } catch (e: Exception) {
        Log.w("SoundManager", "ToneGenerator unavailable: ${e.message}")
        null
    }

    fun playTap() {
        if (!enabled) return
        try {
            toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 55)
        } catch (_: Exception) {}
    }

    fun playWin() {
        if (!enabled) return
        try {
            toneGen?.startTone(ToneGenerator.TONE_CDMA_CONFIRM, 240)
        } catch (_: Exception) {}
    }

    fun playLose() {
        if (!enabled) return
        try {
            toneGen?.startTone(ToneGenerator.TONE_SUP_ERROR, 200)
        } catch (_: Exception) {}
    }

    fun playPurchase() {
        if (!enabled) return
        try {
            toneGen?.startTone(ToneGenerator.TONE_PROP_ACK, 180)
        } catch (_: Exception) {}
    }

    fun playSpinTick() {
        if (!enabled) return
        try {
            toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP2, 40)
        } catch (_: Exception) {}
    }

    fun playGift() {
        if (!enabled) return
        try {
            toneGen?.startTone(ToneGenerator.TONE_DTMF_9, 130)
        } catch (_: Exception) {}
    }

    fun release() {
        try {
            toneGen?.release()
        } catch (_: Exception) {}
    }
}
