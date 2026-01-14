package com.example.appmusic.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import com.example.appmusic.model.Song

@Composable
fun PlayerScreen(
    song: Song?
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = song?.title ?: "Đang phát nhạc",
            fontSize = 20.sp
        )
    }
}
