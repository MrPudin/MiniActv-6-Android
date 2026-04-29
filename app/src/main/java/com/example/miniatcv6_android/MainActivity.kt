package com.example.miniatcv6_android

import android.Manifest
import android.content.ContentUris
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.miniatcv6_android.ui.theme.MiniAtcv6AndroidTheme

class MainActivity : ComponentActivity() {

    private val headsetPowerReceiver = HeadsetPowerReceiver()

    private val requestAudioPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                playFirstSongFromDevice()
            } else {
                Toast.makeText(
                    this,
                    "Permiso de audio denegado",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    private val selectSongLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                Toast.makeText(
                    this,
                    "Iniciar Cancion via Uri",
                    Toast.LENGTH_SHORT
                ).show()

                playUriWithService(uri)
            } else {
                Toast.makeText(
                    this,
                    "No se ha seleccionado ninguna canción",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MiniAtcv6AndroidTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(
                        modifier = Modifier.padding(innerPadding),
                        onPlaySound = {
                            val intent = Intent(this, AudioBroadcastReceiver::class.java).apply {
                                action = ACTION_PLAY_SOUND
                                putExtra(EXTRA_AUDIO_TYPE, AUDIO_SOUND)
                            }

                            sendBroadcast(intent)
                        },
                        onPlaySong = {
                            val intent = Intent(this, AudioBroadcastReceiver::class.java).apply {
                                action = ACTION_PLAY_SONG
                                putExtra(EXTRA_AUDIO_TYPE, AUDIO_SONG)
                            }

                            sendBroadcast(intent)
                        },
                        onPlayUri = {
                            checkAudioPermissionAndPlayFirstSong()
                        },
                        onSelectSong = {
                            selectSongLauncher.launch("audio/*")
                        },
                        onStop = {
                            val intent = Intent(this, AudioBroadcastReceiver::class.java).apply {
                                action = ACTION_STOP
                            }

                            sendBroadcast(intent)
                        }
                    )
                }
            }
        }
    }

    private fun checkAudioPermissionAndPlayFirstSong() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        val permissionGranted = ContextCompat.checkSelfPermission(
            this,
            permission
        ) == PackageManager.PERMISSION_GRANTED

        if (permissionGranted) {
            playFirstSongFromDevice()
        } else {
            requestAudioPermissionLauncher.launch(permission)
        }
    }

    private fun playFirstSongFromDevice() {
        val songs = mutableListOf<Pair<String, Uri>>()

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE
        )

        val collectionUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        contentResolver.query(
            collectionUri,
            projection,
            null,
            null,
            null
        )?.use { cursor ->

            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val title = cursor.getString(titleColumn)

                val contentUri: Uri = ContentUris.withAppendedId(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    id
                )

                songs.add(title to contentUri)
            }
        }

        if (songs.isEmpty()) {
            Toast.makeText(
                this,
                "No se han encontrado canciones en el dispositivo",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val firstSongUri = songs[0].second

        Toast.makeText(
            this,
            "Iniciar Cancion via Uri",
            Toast.LENGTH_SHORT
        ).show()

        playUriWithService(firstSongUri)
    }

    private fun playUriWithService(uri: Uri) {
        val serviceIntent = Intent(this, MusicService::class.java).apply {
            action = ACTION_PLAY_URI
            putExtra(EXTRA_AUDIO_TYPE, AUDIO_URI)
            putExtra(EXTRA_AUDIO_URI, uri.toString())
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        startService(serviceIntent)
    }

    override fun onResume() {
        super.onResume()

        val filter = IntentFilter(Intent.ACTION_HEADSET_PLUG)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(
                headsetPowerReceiver,
                filter,
                RECEIVER_NOT_EXPORTED
            )
        } else {
            registerReceiver(headsetPowerReceiver, filter)
        }
    }

    override fun onPause() {
        unregisterReceiver(headsetPowerReceiver)
        super.onPause()
    }
}

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    onPlaySound: () -> Unit,
    onPlaySong: () -> Unit,
    onPlayUri: () -> Unit,
    onSelectSong: () -> Unit,
    onStop: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Button(onClick = onPlaySound) {
            Text("Iniciar sonido")
        }

        Button(
            modifier = Modifier.padding(top = 16.dp),
            onClick = onPlaySong
        ) {
            Text("Iniciar canción")
        }

        Button(
            modifier = Modifier.padding(top = 16.dp),
            onClick = onPlayUri
        ) {
            Text("Reproducir Uri")
        }

        Button(
            modifier = Modifier.padding(top = 16.dp),
            onClick = onSelectSong
        ) {
            Text("Seleccionar cancion del Reproductor")
        }

        Button(
            modifier = Modifier.padding(top = 16.dp),
            onClick = onStop
        ) {
            Text("Detener")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    MiniAtcv6AndroidTheme {
        MaterialTheme {
            MainScreen(
                onPlaySound = {},
                onPlaySong = {},
                onPlayUri = {},
                onSelectSong = {},
                onStop = {}
            )
        }
    }
}