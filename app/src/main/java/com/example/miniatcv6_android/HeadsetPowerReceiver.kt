package com.example.miniatcv6_android

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class HeadsetPowerReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val serviceIntent = Intent(context, MusicService::class.java)

        when (intent.action) {
            Intent.ACTION_HEADSET_PLUG -> {
                val state = intent.getIntExtra("state", -1)

                if (state == 1) {
                    Toast.makeText(
                        context,
                        "BroadcastReceiver - HEADSET_PLUG-ON",
                        Toast.LENGTH_SHORT
                    ).show()

                    serviceIntent.action = ACTION_PLAY_SONG
                    serviceIntent.putExtra(EXTRA_AUDIO_TYPE, AUDIO_SONG)
                    context.startService(serviceIntent)
                }

                if (state == 0) {
                    Toast.makeText(
                        context,
                        "BroadcastReceiver - HEADSET_PLUG-OFF",
                        Toast.LENGTH_SHORT
                    ).show()

                    serviceIntent.action = ACTION_STOP
                    context.startService(serviceIntent)
                }
            }

            Intent.ACTION_POWER_CONNECTED -> {
                Toast.makeText(
                    context,
                    "BroadcastReceiver - POWER_CONNECTED",
                    Toast.LENGTH_SHORT
                ).show()

                serviceIntent.action = ACTION_PLAY_SONG
                serviceIntent.putExtra(EXTRA_AUDIO_TYPE, AUDIO_SONG)
                context.startService(serviceIntent)
            }

            Intent.ACTION_POWER_DISCONNECTED -> {
                Toast.makeText(
                    context,
                    "BroadcastReceiver - POWER_DISCONNECTED",
                    Toast.LENGTH_SHORT
                ).show()

                serviceIntent.action = ACTION_STOP
                context.startService(serviceIntent)
            }
        }
    }
}