package com.example.miniatcv6_android

import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.IBinder
import android.widget.Toast

class MusicService : Service() {

    private var mediaPlayer: MediaPlayer? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY_SOUND -> {
                playAudioFromRaw(R.raw.sonido)
            }

            ACTION_PLAY_SONG -> {
                playAudioFromRaw(R.raw.cancion)
            }

            ACTION_PLAY_URI -> {
                val uriString = intent.getStringExtra(EXTRA_AUDIO_URI)

                if (uriString != null) {
                    val uri = Uri.parse(uriString)
                    playAudioFromUri(uri)
                } else {
                    Toast.makeText(
                        this,
                        "No se ha recibido ninguna Uri",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            ACTION_STOP -> {
                stopAudio()
            }
        }

        return START_NOT_STICKY
    }

    private fun playAudioFromRaw(audioResId: Int) {
        stopAudio()

        mediaPlayer = MediaPlayer.create(this, audioResId)
        mediaPlayer?.setOnCompletionListener {
            stopAudio()
        }
        mediaPlayer?.start()
    }

    private fun playAudioFromUri(uri: Uri) {
        stopAudio()

        mediaPlayer = MediaPlayer.create(this, uri)

        if (mediaPlayer == null) {
            Toast.makeText(
                this,
                "No se ha podido reproducir la canción",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        mediaPlayer?.setOnCompletionListener {
            stopAudio()
        }

        mediaPlayer?.start()
    }

    private fun stopAudio() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    override fun onDestroy() {
        stopAudio()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}