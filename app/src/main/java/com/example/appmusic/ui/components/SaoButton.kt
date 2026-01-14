package com.example.appmusic.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
fun SaoButton(
    iconNormal: Int,
    iconSelected: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    Image(
        painter = painterResource(
            id = if (selected) iconSelected else iconNormal
        ),
        contentDescription = null,
        modifier = Modifier
            .size(56.dp)
            .clickable { onClick() }
    )
}
