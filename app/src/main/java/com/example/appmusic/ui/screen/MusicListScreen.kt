package com.example.appmusic.ui.screen

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appmusic.model.Song
import com.example.appmusic.player.MusicService
import com.example.appmusic.ui.components.MusicListItem

@Composable
fun MusicListScreen(
    viewModel: MusicListViewModel = viewModel()
) {
    val context = LocalContext.current

    /* ===== DATA FROM ROOM ===== */
    val songs by viewModel.songs.collectAsState()

    /* ===== STATE ===== */
    var selectedSongId by remember { mutableStateOf<String?>(null) }

    /* ===== UI ===== */
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        songs.forEach { song ->

            val isSelected = selectedSongId == song.id

            MusicListItem(
                song = song,
                selected = isSelected,

                onClick = {
                    selectedSongId =
                        if (isSelected) null
                        else song.id
                },

                onPlayNow = {
                    val intent = Intent(context, MusicService::class.java).apply {
                        action = MusicService.ACTION_PLAY
                        putExtra(MusicService.EXTRA_PATH, song.path)
                    }
                    context.startService(intent)
                },

                onPlayNext = {
                    // TODO: queue (bước sau)
                },

                onRemove = {
                    // TODO: remove khỏi list / queue
                    selectedSongId = null
                }
            )
        }
    }
}
