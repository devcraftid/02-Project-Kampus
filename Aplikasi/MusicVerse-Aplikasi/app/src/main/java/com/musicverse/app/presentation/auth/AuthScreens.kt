package com.musicverse.app.presentation.auth

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.musicverse.app.navigation.Graph
import com.musicverse.app.navigation.Screen
import com.musicverse.app.ui.components.MusicVerseButton
import com.musicverse.app.ui.components.MusicVerseTextField
import com.musicverse.app.ui.theme.SpotifyGreen
import androidx.compose.ui.draw.clip
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    navController: NavController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    LaunchedEffect(key1 = true) {
        delay(2000L) // Show splash for 2s
        val role = viewModel.checkSessionAndGetRole()
        if (role != null) {
            val destination = when (role) {
                "admin" -> Graph.Admin.route
                "artist" -> Graph.Artist.route
                else -> Graph.User.route
            }
            navController.navigate(destination) {
                popUpTo(Graph.Auth.route) { inclusive = true }
            }
        } else {
            navController.navigate(Screen.Login.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(id = com.musicverse.app.R.drawable.app_logo),
                contentDescription = "App Logo",
                modifier = Modifier.size(120.dp).clip(androidx.compose.foundation.shape.CircleShape)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "MusicVerse",
                color = SpotifyGreen,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    
    val authState by viewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Success -> {
                val role = (authState as AuthState.Success).role
                Toast.makeText(context, "Login Successful!", Toast.LENGTH_SHORT).show()
                viewModel.resetState()
                
                val destination = when (role) {
                    "admin" -> Graph.Admin.route
                    "artist" -> Graph.Artist.route
                    else -> Graph.User.route
                }
                navController.navigate(destination) {
                    popUpTo(Graph.Auth.route) { inclusive = true }
                }
            }
            is AuthState.Error -> {
                Toast.makeText(context, (authState as AuthState.Error).message, Toast.LENGTH_LONG).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(id = com.musicverse.app.R.drawable.app_logo),
            contentDescription = "App Logo",
            modifier = Modifier.size(80.dp).clip(androidx.compose.foundation.shape.CircleShape)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Log in to MusicVerse",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(48.dp))
        
        MusicVerseTextField(
            value = email,
            onValueChange = { email = it },
            label = "Email address"
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        MusicVerseTextField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            isPassword = true
        )
        Spacer(modifier = Modifier.height(32.dp))
        
        MusicVerseButton(
            text = if (authState is AuthState.Loading) "Logging in..." else "Log In",
            onClick = { viewModel.login(email, password) }
        )
        Spacer(modifier = Modifier.height(24.dp))
        
        TextButton(onClick = { 
            val phoneNumber = "6281413263520"
            val message = "Halo Admin, saya lupa password akun MusicVerse saya dengan email: "
            val url = "https://api.whatsapp.com/send?phone=$phoneNumber&text=${Uri.encode(message)}"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }) {
            Text("Forgot your password?", color = MaterialTheme.colorScheme.onBackground)
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Don't have an account?", color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = { navController.navigate(Screen.Register.route) }) {
                Text("Sign up", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun RegisterScreen(
    navController: NavController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("user") }

    val authState by viewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Success -> {
                val role = (authState as AuthState.Success).role
                Toast.makeText(context, "Registration Successful!", Toast.LENGTH_SHORT).show()
                viewModel.resetState()
                
                val destination = when (role) {
                    "admin" -> Graph.Admin.route
                    "artist" -> Graph.Artist.route
                    else -> Graph.User.route
                }
                navController.navigate(destination) {
                    popUpTo(Graph.Auth.route) { inclusive = true }
                }
            }
            is AuthState.Error -> {
                Toast.makeText(context, (authState as AuthState.Error).message, Toast.LENGTH_LONG).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(id = com.musicverse.app.R.drawable.app_logo),
            contentDescription = "App Logo",
            modifier = Modifier.size(80.dp).clip(androidx.compose.foundation.shape.CircleShape)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Sign up for free to start listening.",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        
        MusicVerseTextField(
            value = name,
            onValueChange = { name = it },
            label = "What's your name?"
        )
        Spacer(modifier = Modifier.height(16.dp))

        MusicVerseTextField(
            value = email,
            onValueChange = { email = it },
            label = "What's your email?"
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        MusicVerseTextField(
            value = password,
            onValueChange = { password = it },
            label = "Create a password",
            isPassword = true
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        MusicVerseTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = "Confirm your password",
            isPassword = true
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Role Selection
        Text("Daftar sebagai:", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            RadioButton(
                selected = selectedRole == "user",
                onClick = { selectedRole = "user" },
                colors = RadioButtonDefaults.colors(selectedColor = SpotifyGreen)
            )
            Text("Pendengar (Publik)", color = MaterialTheme.colorScheme.onBackground)
            
            Spacer(modifier = Modifier.width(16.dp))
            
            RadioButton(
                selected = selectedRole == "artist",
                onClick = { selectedRole = "artist" },
                colors = RadioButtonDefaults.colors(selectedColor = SpotifyGreen)
            )
            Text("Artis (Musisi)", color = MaterialTheme.colorScheme.onBackground)
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        MusicVerseButton(
            text = if (authState is AuthState.Loading) "Signing up..." else "Sign Up",
            onClick = { viewModel.register(email, password, confirmPassword, name, selectedRole) }
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Have an account?", color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = { navController.navigate(Screen.Login.route) {
                popUpTo(Screen.Register.route) { inclusive = true }
            } }) {
                Text("Log in", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
            }
        }
    }
}
