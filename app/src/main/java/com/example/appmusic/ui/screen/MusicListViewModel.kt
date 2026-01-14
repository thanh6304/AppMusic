package com.example.appmusic.ui.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmusic.model.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MusicListViewModel : ViewModel() {

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs

    init {
        loadSongs()
    }

    private fun loadSongs() {
        viewModelScope.launch {
            // ⚠️ TẠM MOCK – thay bằng Room sau
            _songs.value = List(5) {
                Song(
                    id = it.toString(),
                    title = "Bài hát ${it + 1}",
                    artist = "Unknown",
                    duration = 180000L,
                    path = "/sdcard/Music/song${it + 1}.mp3"
                )
            }
        }
    }
}
