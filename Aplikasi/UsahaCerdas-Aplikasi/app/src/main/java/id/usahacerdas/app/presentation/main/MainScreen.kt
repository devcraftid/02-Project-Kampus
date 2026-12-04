package id.usahacerdas.app.presentation.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import id.usahacerdas.app.presentation.home.HomeScreen
import id.usahacerdas.app.presentation.transaction.TransactionScreen
import id.usahacerdas.app.presentation.product.ProductScreen
import id.usahacerdas.app.presentation.report.ReportScreen
import id.usahacerdas.app.presentation.account.AccountScreen

sealed class BottomNavItem(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Beranda : BottomNavItem("beranda", "Beranda", Icons.Default.Home)
    object Transaksi : BottomNavItem("transaksi", "Transaksi", Icons.Default.ShoppingCart)
    object Produk : BottomNavItem("produk", "Produk", Icons.Default.Inventory)
    object Laporan : BottomNavItem("laporan", "Laporan", Icons.Default.PieChart)
    object Akun : BottomNavItem("akun", "Akun", Icons.Default.AccountCircle)
}

@Composable
fun MainScreen(
    onLogout: () -> Unit,
    onNavigateToPos: () -> Unit,
    onNavigateToAi: () -> Unit,
    onNavigateToAddProduct: () -> Unit,
    onNavigateToCustomer: () -> Unit
) {
    val navController = rememberNavController()

    val items = listOf(
        BottomNavItem.Beranda,
        BottomNavItem.Transaksi,
        BottomNavItem.Produk,
        BottomNavItem.Laporan,
        BottomNavItem.Akun
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                items.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = { Text(item.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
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
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Beranda.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomNavItem.Beranda.route) {
                HomeScreen(
                    onNavigateToAi = onNavigateToAi
                )
            }
            composable(BottomNavItem.Transaksi.route) {
                TransactionScreen(
                    onNavigateToPos = onNavigateToPos
                )
            }
            composable(BottomNavItem.Produk.route) {
                ProductScreen(
                    onNavigateToAddProduct = onNavigateToAddProduct
                )
            }
            composable(BottomNavItem.Laporan.route) {
                ReportScreen()
            }
            composable(BottomNavItem.Akun.route) {
                AccountScreen(
                    onLogout = onLogout,
                    onNavigateToCustomer = onNavigateToCustomer
                )
            }
        }
    }
}
