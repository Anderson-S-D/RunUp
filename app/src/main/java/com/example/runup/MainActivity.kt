package com.example.runup

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

import com.example.runup.ui.theme.ui.auth.LoginScreen
import com.example.runup.ui.theme.ui.auth.RegisterScreen
import com.example.runup.ui.theme.ui.dashboard.DashboardScreen
import com.example.runup.ui.theme.ui.tracking.LiveTrackingScreen
import com.example.runup.ui.theme.ui.streaks.StreaksScreen
import com.example.runup.ui.theme.ui.history.HistoryScreen
import com.example.runup.ui.theme.ui.profile.ProfileScreen
import com.example.runup.ui.theme.ui.components.BottomNav

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                RunUpApp()
            }
        }
    }
}

@Composable
fun RunUpApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val screensWithBottomNav = listOf("dashboard", "tracking", "streaks", "profile")
    val showBottomBar = currentRoute in screensWithBottomNav

    Scaffold(
        containerColor = Color(0xFF0D1321),
        bottomBar = {
            if (showBottomBar) {
                BottomNav(navController = navController, currentRoute = currentRoute)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "login",
            modifier = Modifier.padding(innerPadding).fillMaxSize()
        ) {
            composable("login") {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate("dashboard") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate("register") }
                )
            }
            composable("register") {
                RegisterScreen(
                    onRegisterSuccess = {
                        navController.navigate("dashboard") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }
            composable("dashboard") {
                DashboardScreen(onStartActivity = { navController.navigate("tracking") })
            }
            composable("tracking") {
                LiveTrackingScreen(onStop = { navController.popBackStack() })
            }
            composable("streaks") { StreaksScreen() }
            composable("history") { HistoryScreen() }
            composable("profile") {
                ProfileScreen(
                    userWeightKg = 70f,
                    onWeightChange = {},
                    onEnableActiveRecovery = {},
                    onLogout = {
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}