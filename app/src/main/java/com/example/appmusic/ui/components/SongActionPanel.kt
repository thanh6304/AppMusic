package com.example.appmusic.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.appmusic.R
import kotlinx.coroutines.delay
import com.example.appmusic.ui.components.SaoButton

@Composable
fun SongActionPanel(
    visible: Boolean,
    onPlayNow: () -> Unit,
    onPlayNext: () -> Unit,
    onRemove: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(
            initialOffsetX = { it },
            animationSpec = tween(260, easing = FastOutSlowInEasing)
        ) + fadeIn(),
        exit = slideOutHorizontally(
            targetOffsetX = { it },
            animationSpec = tween(180)
        ) + fadeOut()
    ) {
        Column(
            modifier = Modifier
                .width(64.dp)
                .padding(start = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            AnimatedActionIcon(
                icon = R.drawable.start,
                iconOn = R.drawable.start_on,
                delay = 0,
                onClick = onPlayNow
            )

            AnimatedActionIcon(
                icon = R.drawable.plus,
                iconOn = R.drawable.plus_on,
                delay = 60,
                onClick = onPlayNext
            )

            AnimatedActionIcon(
                icon = R.drawable.minus,
                iconOn = R.drawable.minus_on,
                delay = 120,
                onClick = onRemove
            )
        }
    }
}


@Composable
private fun AnimatedActionIcon(
    icon: Int,
    iconOn: Int,
    delay: Int,
    onClick: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(delay.toLong())
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(
            initialOffsetX = { it / 2 },
            animationSpec = tween(220, easing = LinearOutSlowInEasing)
        ) + fadeIn()
    ) {
        SaoButton(
            iconNormal = icon,
            iconSelected = iconOn,
            selected = false,
            onClick = onClick
        )
    }
}
