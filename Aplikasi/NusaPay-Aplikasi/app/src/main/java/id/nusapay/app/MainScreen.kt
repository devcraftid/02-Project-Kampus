package id.nusapay.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nusapay.feature.dashboard.presentation.DashboardScreen
import com.nusapay.feature.dashboard.presentation.notification.NotificationScreen
import com.nusapay.feature.profile.presentation.ProfileScreen
import com.nusapay.feature.transaction.presentation.history.HistoryScreen

sealed class BottomNavItem(val route: String, val title: String, val icon: ImageVector) {
    object Home : BottomNavItem("home", "Home", Icons.Default.Home)
    object Transaction : BottomNavItem(
        route = "transaction",
        title = "Transaksi",
        icon = Icons.Default.List
    )
    object Qris : BottomNavItem(
        route = "qris",
        title = "QRIS",
        icon = Icons.Default.CameraAlt
    )
    object Notification : BottomNavItem("notification_tab", "Notifikasi", Icons.Default.Notifications)
    object Profile : BottomNavItem("profile_tab", "Akun Saya", Icons.Default.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    parentNavController: NavController
) {
    val bottomNavController = rememberNavController()
    
    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = bottomNavController)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { bottomNavController.navigate(BottomNavItem.Qris.route) {
                    popUpTo(bottomNavController.graph.startDestinationId) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                } },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = "QRIS")
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            BottomNavGraph(
                navController = bottomNavController,
                parentNavController = parentNavController
            )
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Transaction,
        BottomNavItem.Notification,
        BottomNavItem.Profile
    )
    
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        tonalElevation = 8.dp
    ) {
        items.forEachIndexed { index, item ->
            // Insert empty space for center FAB
            if (index == 2) {
                NavigationBarItem(
                    selected = false,
                    onClick = { },
                    icon = { },
                    enabled = false,
                    alwaysShowLabel = false
                )
            }
            
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.title) },
                label = { Text(item.title) },
                selected = currentRoute == item.route,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

@Composable
fun BottomNavGraph(
    navController: NavHostController,
    parentNavController: NavController
) {
    NavHost(
        navController = navController,
        startDestination = BottomNavItem.Home.route
    ) {
        composable(BottomNavItem.Home.route) {
            DashboardScreen(
                onNavigateToTransfer = { parentNavController.navigate("transfer") },
                onNavigateToExchange = { parentNavController.navigate("exchange") },
                onNavigateToDeposit = { parentNavController.navigate("deposit") },
                onNavigateToWithdraw = { parentNavController.navigate("withdraw") },
                onNavigateToWallets = { parentNavController.navigate("wallets") },
                onNavigateToPromo = { parentNavController.navigate("promo") },
                onNavigateToCashback = { parentNavController.navigate("cashback") },
                onNavigateToVoucher = { parentNavController.navigate("voucher") },
                onNavigateToReward = { parentNavController.navigate("reward") },
                onNavigateToHistory = { navController.navigate(BottomNavItem.Transaction.route) },
                onNavigateToProfile = { navController.navigate(BottomNavItem.Profile.route) },
                onNavigateToNotification = { navController.navigate(BottomNavItem.Notification.route) }
            )
        }
        composable(BottomNavItem.Transaction.route) {
            HistoryScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable(BottomNavItem.Qris.route) {
            QrisScreen(
                onNavigateToMyQr = { navController.navigate("my_qr") },
                onNavigateToRequestQr = { navController.navigate("request_qr") }
            )
        }
        composable("my_qr") {
            com.nusapay.feature.dashboard.presentation.qris.MyQrScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("request_qr") {
            com.nusapay.feature.dashboard.presentation.qris.RequestQrScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(BottomNavItem.Notification.route) {
            NotificationScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable(BottomNavItem.Profile.route) {
            ProfileScreen(
                onNavigateBack = { navController.navigateUp() },
                onNavigateToLogin = { 
                    parentNavController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToSecurity = { parentNavController.navigate("security") },
                onNavigateToKyc = { parentNavController.navigate("kyc") },
                onNavigateToReferral = { parentNavController.navigate("referral") },
                onNavigateToWallets = { parentNavController.navigate("wallets") },
                onNavigateToMyProfile = { parentNavController.navigate("myprofile") },
                onNavigateToMyInfo = { parentNavController.navigate("myinfo") },
                onNavigateToBeneficiary = { parentNavController.navigate("beneficiary") },
                onNavigateToRewards = { parentNavController.navigate("reward") },
                onNavigateToLanguage = { parentNavController.navigate("language") },
                onNavigateToHelp = { parentNavController.navigate("help") },
                onNavigateToPrivacy = { parentNavController.navigate("privacy") },
                onNavigateToTerms = { parentNavController.navigate("terms") }
            )
        }
    }
}
