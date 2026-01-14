package com.example.appmusic.player

import android.app.Service
import android.content.Intent
import android.os.IBinder

class MusicService : Service() {

    private lateinit var musicPlayer: MusicPlayer

    override fun onCreate() {
        super.onCreate()
        musicPlayer = MusicPlayer(applicationContext)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        when (intent?.action) {
            ACTION_PLAY -> {
                val path = intent.getStringExtra(EXTRA_PATH)
                if (path != null) {
                    musicPlayer.play(path)
                }
            }

            ACTION_PAUSE -> {
                musicPlayer.pause()
            }

            ACTION_STOP -> {
                musicPlayer.stop()
            }
        }

        return START_STICKY
    }

    override fun onDestroy() {
        musicPlayer.release()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_PLAY = "ACTION_PLAY"
        const val ACTION_PAUSE = "ACTION_PAUSE"
        const val ACTION_STOP = "ACTION_STOP"
        const val EXTRA_PATH = "EXTRA_PATH"
    }
}
