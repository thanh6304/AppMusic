package com.example.appmusic.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.appmusic.model.Song
import com.example.appmusic.ui.screen.MusicListScreen
import com.example.appmusic.ui.screen.PlayerScreen
import com.example.appmusic.ui.screen.SplashScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    songs: List<Song>,
    selectedSong: Song?,
    onSongClick: (Song) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {

        composable("splash") {
            SplashScreen {
                navController.navigate("home") {
                    popUpTo("splash") { inclusive = true }
                }
            }
        }

        composable(route = "home") {
            MusicListScreen()
        }


        composable("player") {
            PlayerScreen(
                song = selectedSong
            )
        }

        composable("search") { }
        composable("chat") { }
        composable("account") { }
        composable("settings") { }
    }
}
