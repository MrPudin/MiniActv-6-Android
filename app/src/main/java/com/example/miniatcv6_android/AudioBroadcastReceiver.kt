package com.example.miniatcv6_android

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class AudioBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val serviceIntent = Intent(context, MusicService::class.java)

        when (intent.action) {
            ACTION_PLAY_SOUND -> {
                Toast.makeText(
                    context,
                    "BroadcastReceiver - Inicio reproducción sonido",
                    Toast.LENGTH_SHORT
                ).show()

                serviceIntent.action = ACTION_PLAY_SOUND
                serviceIntent.putExtra(EXTRA_AUDIO_TYPE, AUDIO_SOUND)
                context.startService(serviceIntent)
            }

            ACTION_PLAY_SONG -> {
                Toast.makeText(
                    context,
                    "BroadcastReceiver - Inicio reproducción canción",
                    Toast.LENGTH_SHORT
                ).show()

                serviceIntent.action = ACTION_PLAY_SONG
                serviceIntent.putExtra(EXTRA_AUDIO_TYPE, AUDIO_SONG)
                context.startService(serviceIntent)
            }

            ACTION_STOP -> {
                Toast.makeText(
                    context,
                    "BroadcastReceiver - Detencion reproduccion",
                    Toast.LENGTH_SHORT
                ).show()

                serviceIntent.action = ACTION_STOP
                context.startService(serviceIntent)
            }
        }
    }
}