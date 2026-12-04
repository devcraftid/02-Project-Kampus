package id.usahacerdas.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import id.usahacerdas.app.presentation.auth.login.LoginScreen
import id.usahacerdas.app.presentation.auth.register.RegisterScreen
import id.usahacerdas.app.presentation.main.MainScreen
import id.usahacerdas.app.presentation.pos.PosScreen
import id.usahacerdas.app.presentation.ai.AiScreen
import id.usahacerdas.app.domain.repository.AuthRepository
import id.usahacerdas.app.presentation.product.AddProductScreen
import id.usahacerdas.app.presentation.components.CameraScannerScreen
import id.usahacerdas.app.presentation.contact.CustomerScreen
import id.usahacerdas.app.presentation.auth.login.ForgotPasswordScreen

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object ForgotPassword : Screen("forgot_password")
}

@Composable
fun AppNavigation(authRepository: AuthRepository) {
    val navController = rememberNavController()

    // Cek apakah user sudah login
    val startDestination = if (authRepository.isUserLoggedIn()) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToForgotPassword = {
                    navController.navigate(Screen.ForgotPassword.route)
                }
            )
        }

        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            MainScreen(
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                onNavigateToPos = {
                    navController.navigate("pos")
                },
                onNavigateToAi = {
                    navController.navigate("ai")
                },
                onNavigateToAddProduct = {
                    navController.navigate("addProduct")
                },
                onNavigateToCustomer = {
                    navController.navigate("customer")
                }
            )
        }

        composable("customer") {
            CustomerScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("pos") { backStackEntry ->
            val barcodeResult = backStackEntry.savedStateHandle.get<String>("barcodeResult")
            backStackEntry.savedStateHandle.remove<String>("barcodeResult")
            
            PosScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToScanner = {
                    navController.navigate("scanner")
                },
                barcodeResult = barcodeResult
            )
        }

        composable("ai") {
            AiScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("addProduct") { backStackEntry ->
            val barcodeResult = backStackEntry.savedStateHandle.get<String>("barcodeResult")
            // Clear the result so it isn't consumed again on recomposition
            backStackEntry.savedStateHandle.remove<String>("barcodeResult")

            AddProductScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToScanner = { navController.navigate("scanner") },
                barcodeResult = barcodeResult
            )
        }

        composable("scanner") {
            CameraScannerScreen(
                onBarcodeScanned = { barcode: String ->
                    navController.previousBackStackEntry?.savedStateHandle?.set("barcodeResult", barcode)
                    navController.popBackStack()
                },
                onClose = { navController.popBackStack() }
            )
        }
    }
}
