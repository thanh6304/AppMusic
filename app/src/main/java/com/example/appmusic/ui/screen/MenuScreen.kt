package com.example.appmusic.ui.screen

import android.util.Log
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import com.example.appmusic.R
import com.example.appmusic.ui.components.SaoMenuIcon
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/* ===================== CONSTANT ===================== */

private val MENU_STEP = 72.dp
private val MENU_BASE_OFFSET_Y = (-120).dp
private val PANEL_ITEM_HEIGHT = 64.dp
private const val PANEL_VISIBLE_COUNT = 5
private const val PANEL_EXIT_DURATION = 200L

/* ===================== MENU SCREEN ===================== */

@Composable
fun MenuScreen(navController: NavController) {

    var selectedMenu by remember { mutableStateOf(-1) }
    var menuVisible by remember { mutableStateOf(false) }
    var showPanel by remember { mutableStateOf(false) }

    val menuItems = listOf(
        Triple(R.drawable.ic_settings_normal, R.drawable.ic_settings_selected, "settings"),
        Triple(R.drawable.ic_user_normal, R.drawable.ic_user_selected, "account"),
        Triple(R.drawable.ic_chat_normal, R.drawable.ic_chat_selected, "chat"),
        Triple(R.drawable.ic_search_normal, R.drawable.ic_search_selected, "search"),
        Triple(R.drawable.ic_home_normal, R.drawable.ic_home_selected, "home"),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E0E0E))
            .pointerInput(showPanel) {
                if (!showPanel) {
                    detectVerticalDragGestures { _, drag ->
                        when {
                            drag > 30 -> menuVisible = true
                            drag < -30 -> {
                                menuVisible = false
                                selectedMenu = -1
                                showPanel = false
                            }
                        }
                    }
                }
            }
    ) {

        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Vuốt xuống để mở menu",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 16.sp
            )
        }

        if (menuVisible && selectedMenu >= 0) {
            Image(
                painter = painterResource(R.drawable.arrow_selected),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(y = MENU_BASE_OFFSET_Y + MENU_STEP * selectedMenu)
                    .width(180.dp)
                    .height(240.dp)
                    .zIndex(2f)
            )
        }

        AnimatedVisibility(
            visible = showPanel && selectedMenu >= 0,
            enter =
                slideInHorizontally(
                    initialOffsetX = { -it },
                    animationSpec = tween(280, easing = FastOutSlowInEasing)
                ) +
                        expandHorizontally(
                            expandFrom = Alignment.Start,
                            animationSpec = tween(280, easing = FastOutSlowInEasing)
                        ),
            exit =
                shrinkHorizontally(
                    shrinkTowards = Alignment.Start,
                    animationSpec = tween(PANEL_EXIT_DURATION.toInt())
                ) +
                        slideOutHorizontally(
                            targetOffsetX = { -it },
                            animationSpec = tween(PANEL_EXIT_DURATION.toInt())
                        ),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(y = MENU_BASE_OFFSET_Y + MENU_STEP * selectedMenu)
                .padding(end = 98.dp)
                .clipToBounds()
                .zIndex(1f)
        ) {
            GlobalPanelVideoStyle()
        }

        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 28.dp, y = MENU_BASE_OFFSET_Y)
                .padding(end = 20.dp)
        ) {
            menuItems.forEachIndexed { index, item ->

                val transition = updateTransition(menuVisible, label = "menu$index")

                val alpha by transition.animateFloat(
                    transitionSpec = { tween(220, delayMillis = index * 70) },
                    label = "alpha"
                ) { if (it) 1f else 0f }

                val offsetY by transition.animateDp(
                    transitionSpec = { tween(220, delayMillis = index * 70) },
                    label = "offsetY"
                ) { if (it) MENU_STEP * index else MENU_STEP * index - 16.dp }

                Box(
                    modifier = Modifier
                        .offset(y = offsetY)
                        .alpha(alpha)
                        .width(80.dp)
                ) {
                    val scope = rememberCoroutineScope()

                    SaoMenuIcon(
                        iconNormal = item.first,
                        iconSelected = item.second,
                        selected = selectedMenu == index
                    ) {
                        if (selectedMenu == index) {
                            showPanel = false
                            scope.launch {
                                delay(PANEL_EXIT_DURATION)
                                selectedMenu = -1
                            }
                        } else {
                            selectedMenu = index
                            showPanel = true
                            if (item.third != "home") {
                                navController.navigate(item.third)
                            }
                        }
                    }
                }
            }
        }
    }
}

/* ===================== PANEL – VIDEO STYLE + BOUNCE ===================== */

@Composable
private fun GlobalPanelVideoStyle() {

    val itemCount = 20
    val panelHeight = PANEL_ITEM_HEIGHT * PANEL_VISIBLE_COUNT

    val panelHeightPx = with(LocalDensity.current) { panelHeight.toPx() }
    val itemHeightPx = with(LocalDensity.current) { PANEL_ITEM_HEIGHT.toPx() }
    val spacingPx = with(LocalDensity.current) { 2.dp.toPx() }

    val contentHeight = itemCount * (itemHeightPx + spacingPx)
    val minOffset = panelHeightPx - contentHeight
    val maxOffset = 0f

    var scrollOffset by remember { mutableStateOf(0f) }
    var selectedItemIndex by remember { mutableStateOf<Int?>(null) }

    val animatedOffset by animateFloatAsState(
        targetValue = scrollOffset,
        animationSpec = tween(180, easing = LinearOutSlowInEasing),
        label = "scrollOffset"
    )

    Box(
        modifier = Modifier
            .width(260.dp)
            .height(panelHeight)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount ->

                        val next = scrollOffset + dragAmount

                        scrollOffset = when {
                            next > maxOffset ->
                                maxOffset + (next - maxOffset) * 0.35f

                            next < minOffset ->
                                minOffset + (next - minOffset) * 0.35f

                            else -> next
                        }
                    },
                    onDragEnd = {
                        scrollOffset = scrollOffset.coerceIn(minOffset, maxOffset)
                    }
                )
            }
    ) {

        for (index in 0 until itemCount) {

            val itemTop =
                index * (itemHeightPx + spacingPx) + animatedOffset

            Box(
                modifier = Modifier
                    .offset { IntOffset(0, itemTop.toInt()) }
                    .fillMaxWidth()
                    .height(PANEL_ITEM_HEIGHT)
                    .clickable { selectedItemIndex = index }
            ) {
                Image(
                    painter = painterResource(
                        if (selectedItemIndex == index)
                            R.drawable.item_bg_selected
                        else
                            R.drawable.item_bg_normal
                    ),
                    contentDescription = null,
                    contentScale = ContentScale.FillHeight,
                    modifier = Modifier.matchParentSize()
                )

                Text(
                    text = "Bài hát ${index + 1}",
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 72.dp),
                    color = if (selectedItemIndex == index)
                        Color.White else Color.Black,
                    fontSize = 14.sp
                )
            }
        }
    }
}
