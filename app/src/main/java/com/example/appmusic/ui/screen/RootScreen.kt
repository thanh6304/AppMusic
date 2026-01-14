package com.example.appmusic.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.example.appmusic.model.Song
import com.example.appmusic.ui.navigation.AppNavHost

@Composable
fun RootScreen(
    navController: NavHostController,
    songs: List<Song>,
    selectedSong: Song?,
    onSongClick: (Song) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {

        // Nội dung chính
        AppNavHost(
            navController = navController,
            songs = songs,
            selectedSong = selectedSong,
            onSongClick = onSongClick
        )

        // HUD menu – DÙNG CHUNG navController
        MenuScreen(navController = navController)
    }
}

