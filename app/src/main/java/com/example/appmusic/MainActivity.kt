package com.example.appmusic

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.compose.runtime.*
import androidx.navigation.compose.rememberNavController
import com.example.appmusic.data.local.AppDatabase
import com.example.appmusic.model.Song
import com.example.appmusic.model.toEntity
import com.example.appmusic.model.toSong
import com.example.appmusic.ui.navigation.AppNavHost
import kotlinx.coroutines.launch
import com.example.appmusic.ui.screen.RootScreen


class MainActivity : ComponentActivity() {

    companion object {
        private const val PERMISSION_REQUEST_CODE = 100
        private const val TAG = "MUSIC_SCAN"
    }

    private lateinit var db: AppDatabase
    private val songList = mutableStateListOf<Song>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        db = AppDatabase.getInstance(this)

        if (hasAudioPermission()) {
            loadSongs()
        } else {
            requestAudioPermission()
        }

        setContent {
            val navController = rememberNavController()
            var currentSong by remember { mutableStateOf<Song?>(null) }

            RootScreen(
                navController = navController, // 👈 TRUYỀN 1 NAV DUY NHẤT
                songs = songList,
                selectedSong = currentSong,
                onSongClick = { song ->
                    currentSong = song
                }
            )
        }

    }

    // ================= QUYỀN =================
    private fun hasAudioPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_MEDIA_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestAudioPermission() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_AUDIO)
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQUEST_CODE)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            loadSongs()
        } else {
            Log.e(TAG, "User từ chối quyền đọc nhạc")
        }
    }

    // ================= ROOM FLOW =================
    private fun loadSongs() {
        lifecycleScope.launch {
            val entities = db.songDao().getAll()
            if (entities.isNotEmpty()) {
                songList.clear()
                songList.addAll(entities.map { it.toSong() })
                Log.d(TAG, "Load ${songList.size} bài từ Room DB")
            } else {
                scanMusic()
                saveSongsToDb()
            }
        }
    }

    private fun saveSongsToDb() {
        lifecycleScope.launch {
            db.songDao().insertAll(songList.map { it.toEntity() })
            Log.d(TAG, "Đã lưu ${songList.size} bài vào Room DB")
        }
    }

    // ================= QUÉT NHẠC =================
    private fun scanMusic() {
        songList.clear()
        val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DURATION
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"

        contentResolver.query(uri, projection, selection, null, null)?.use { cursor ->
            val titleIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val pathIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val durationIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)

            while (cursor.moveToNext()) {
                val song = Song(
                    title = cursor.getString(titleIndex),
                    artist = cursor.getString(artistIndex),
                    duration = cursor.getLong(durationIndex),
                    localPath = cursor.getString(pathIndex)
                )
                songList.add(song)
            }
        }

        Log.d(TAG, "Quét được ${songList.size} bài nhạc")
    }
}
