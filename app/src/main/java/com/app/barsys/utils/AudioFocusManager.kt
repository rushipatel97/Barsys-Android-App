package com.app.barsys.utils

import android.content.Context
import android.media.AudioManager
import android.media.AudioManager.OnAudioFocusChangeListener

class AudioFocusManager(context: Context) {
    private val audioManager: AudioManager
    private val audioFocusChangeListener: OnAudioFocusChangeListener

    init {
        audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

        // Define your audio focus change listener
        audioFocusChangeListener = OnAudioFocusChangeListener {
            // Handle audio focus changes if needed
        }
    }

    fun stopOtherAppsAudio() {
        // Request audio focus
        val result = audioManager.requestAudioFocus(
            audioFocusChangeListener,
            AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN
        )
        if (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            // Audio focus granted, now you can stop other apps playing audio
            audioManager.abandonAudioFocus(audioFocusChangeListener)
        }
    }
}
