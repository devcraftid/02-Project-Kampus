package com.musicverse.app.navigation

sealed class Graph(val route: String) {
    object Root : Graph("root_graph")
    object Auth : Graph("auth_graph")
    object User : Graph("user_graph")
    object Artist : Graph("artist_graph")
    object Admin : Graph("admin_graph")
}

sealed class Screen(val route: String) {
    // Auth Routes
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")
    
    // User Main Routes (Bottom Navigation)
    object Home : Screen("home")
    object Explore : Screen("explore")
    object Search : Screen("search")
    object Library : Screen("library")
    object Profile : Screen("profile")
    
    // Additional User Routes
    object Player : Screen("player/{songId}") {
        fun createRoute(songId: String) = "player/$songId"
    }
    object PlaylistDetail : Screen("playlist/{playlistId}") {
        fun createRoute(playlistId: String) = "playlist/$playlistId"
    }
    
    // Artist Dashboard
    object ArtistDashboard : Screen("artist_dashboard_home")
    object ArtistSongManagement : Screen("artist_songs")
    object ArtistAnalytics : Screen("artist_analytics")
    
    // Admin Dashboard
    object AdminDashboard : Screen("admin_dashboard_home")
    object AdminUserManagement : Screen("admin_users")
    object AdminSongApproval : Screen("admin_songs")
    object AdminReports : Screen("admin_reports")
}
