package com.musicverse.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.musicverse.app.presentation.auth.LoginScreen
import com.musicverse.app.presentation.auth.RegisterScreen
import com.musicverse.app.presentation.auth.SplashScreen

import com.musicverse.app.presentation.home.HomeScreen
import com.musicverse.app.presentation.explore.ExploreScreen
import com.musicverse.app.presentation.explore.SearchScreen
import com.musicverse.app.presentation.library.LibraryScreen
import com.musicverse.app.presentation.library.PlaylistDetailScreen
import com.musicverse.app.presentation.profile.ProfileScreen
import com.musicverse.app.presentation.player.PlayerScreen

import com.musicverse.app.presentation.artist.ArtistDashboardScreen
import com.musicverse.app.presentation.admin.AdminDashboardScreen

@Composable
fun MusicVerseNavGraph(
    navController: NavHostController,
    startDestination: String = Graph.Auth.route
) {
    NavHost(
        navController = navController,
        route = Graph.Root.route,
        startDestination = startDestination
    ) {
        // 1. AUTH GRAPH
        navigation(
            route = Graph.Auth.route,
            startDestination = Screen.Splash.route
        ) {
            composable(route = Screen.Splash.route) {
                SplashScreen(navController)
            }
            composable(route = Screen.Login.route) {
                LoginScreen(navController)
            }
            composable(route = Screen.Register.route) {
                RegisterScreen(navController)
            }
        }
        
        // 2. USER GRAPH
        navigation(
            route = Graph.User.route,
            startDestination = Screen.Home.route
        ) {
            composable(route = Screen.Home.route) {
                HomeScreen(navController)
            }
            composable(route = Screen.Explore.route) {
                ExploreScreen(navController)
            }
            composable(route = Screen.Search.route) {
                SearchScreen(navController)
            }
            composable(route = Screen.Library.route) {
                LibraryScreen(navController)
            }
            composable(route = Screen.Profile.route) {
                ProfileScreen(navController)
            }
            composable(route = Screen.Player.route) { backStackEntry ->
                val songId = backStackEntry.arguments?.getString("songId")
                PlayerScreen(navController, songId)
            }
            composable(route = Screen.PlaylistDetail.route) { backStackEntry ->
                val playlistId = backStackEntry.arguments?.getString("playlistId")
                PlaylistDetailScreen(navController, playlistId)
            }
        }
        
        // 3. ARTIST GRAPH
        navigation(
            route = Graph.Artist.route,
            startDestination = Screen.ArtistDashboard.route
        ) {
            composable(route = Screen.ArtistDashboard.route) {
                ArtistDashboardScreen(navController)
            }
            composable(route = Screen.ArtistSongManagement.route) {
                PlaceholderScreen("Artist Song Management")
            }
            composable(route = Screen.ArtistAnalytics.route) {
                PlaceholderScreen("Artist Analytics")
            }
        }
        
        // 4. ADMIN GRAPH
        navigation(
            route = Graph.Admin.route,
            startDestination = Screen.AdminDashboard.route
        ) {
            composable(route = Screen.AdminDashboard.route) {
                AdminDashboardScreen(navController)
            }
            composable(route = Screen.AdminUserManagement.route) {
                PlaceholderScreen("Admin User Management")
            }
            composable(route = Screen.AdminSongApproval.route) {
                PlaceholderScreen("Admin Song Approval")
            }
            composable(route = Screen.AdminReports.route) {
                PlaceholderScreen("Admin Reports")
            }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = title)
    }
}
