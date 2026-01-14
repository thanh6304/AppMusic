package com.example.appmusic.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appmusic.R
import com.example.appmusic.model.Song
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.draw.alpha


@Composable
fun MusicListItem(
    song: Song,
    selected: Boolean,
    onClick: () -> Unit,
    onPlayNow: () -> Unit,
    onPlayNext: () -> Unit,
    onRemove: () -> Unit
) {
    val offsetX by animateDpAsState(
        targetValue = if (selected) (-56).dp else 0.dp,
        animationSpec = tween(durationMillis = 220),
        label = "itemOffset"
    )

    val bgAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(180),
        label = "bgAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp).offset(x = offsetX)
    ) {

        Image(
            painter = painterResource(
                if (selected)
                    R.drawable.item_bg_selected
                else
                    R.drawable.item_bg_normal
            ),
            contentDescription = null,
            contentScale = ContentScale.FillHeight,
            modifier = Modifier
                .matchParentSize().alpha(bgAlpha)
                .clickable { onClick() }
        )

        Text(
            text = song.title,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 72.dp),
            color = if (selected) Color.White else Color.Black,
            fontSize = 14.sp,
            maxLines = 1
        )

        if (selected) {
            SongActionPanel(
                visible = true,
                onPlayNow = onPlayNow,
                onPlayNext = onPlayNext,
                onRemove = onRemove
            )
        }
    }
}

