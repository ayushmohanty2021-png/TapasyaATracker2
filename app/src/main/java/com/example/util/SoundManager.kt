package com.example.util

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object SoundManager {
    private var isMuted = false

    fun toggleMute(): Boolean {
        isMuted = !isMuted
        return isMuted
    }

    fun isMuted(): Boolean = isMuted

    fun playCompletionChime(context: Context) {
        if (isMuted) return
        try {
            val toneG = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
            toneG.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 300)
            vibrate(context, 400)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playStartChime(context: Context) {
        if (isMuted) return
        try {
            val toneG = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 60)
            toneG.startTone(ToneGenerator.TONE_PROP_BEEP, 200)
            vibrate(context, 150)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playLevelUpSound(context: Context) {
        if (isMuted) return
        try {
            val toneG = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100)
            toneG.startTone(ToneGenerator.TONE_CDMA_ABBR_ALERT, 500)
            vibrate(context, 500)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun vibrate(context: Context, durationMs: Long) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
