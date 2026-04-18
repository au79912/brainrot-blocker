package com.brainrotblocker.audio

import android.content.Context
import android.media.AudioManager

class AudioMuteManager(context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var wasMutedByUs = false

    fun mute() {
        if (wasMutedByUs) return
        audioManager.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            AudioManager.ADJUST_MUTE,
            0 // no UI
        )
        wasMutedByUs = true
    }

    fun unmute() {
        if (!wasMutedByUs) return
        audioManager.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            AudioManager.ADJUST_UNMUTE,
            0
        )
        wasMutedByUs = false
    }

    // Always call in onDestroy to prevent leaving device permanently muted
    fun release() {
        if (wasMutedByUs) unmute()
    }
}
