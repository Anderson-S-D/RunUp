package com.example.runup

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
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
import com.example.runup.ui.theme.ui.theme.RunUpTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RunUpTheme {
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

    val context = LocalContext.current
    val startDestination = remember {
        val container = (context.applicationContext as RunUpApplication).container
        if (container.authRepository.currentUserId != null) "dashboard" else "login"
    }

    val screensWithBottomNav = listOf("dashboard", "tracking", "streaks", "history", "profile")
    val showBottomBar = currentRoute in screensWithBottomNav

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                BottomNav(navController = navController, currentRoute = currentRoute)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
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
            composable("history") { HistoryScreen(viewModel = viewModel()) }
            composable("profile") {
                ProfileScreen(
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