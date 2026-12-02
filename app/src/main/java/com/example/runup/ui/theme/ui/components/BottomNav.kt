package com.example.runup.ui.theme.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.example.runup.R

data class BottomNavItem(
    @get:StringRes val titleRes: Int,
    val icon: ImageVector,
    val route: String
)

@Composable
fun BottomNav(navController: NavController, currentRoute: String?) {
    val items = listOf(
        BottomNavItem(R.string.nav_dashboard, Icons.Default.Home, "dashboard"),
        BottomNavItem(R.string.nav_map, Icons.Default.Place, "tracking"),
        BottomNavItem(R.string.nav_streaks, Icons.Default.Favorite, "streaks"),
        BottomNavItem(R.string.nav_history, Icons.Default.History, "history"),
        BottomNavItem(R.string.nav_profile, Icons.Default.Person, "profile")
    )

    NavigationBar(
        containerColor = Color(0xFF0B101E),
        modifier = Modifier.fillMaxWidth()
    ) {
        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = stringResource(item.titleRes)) },
                label = {
                    Text(
                        text = stringResource(item.titleRes),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = Color.White,
                    indicatorColor = Color(0xFF10B981),
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                )
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.CenterVertically)
                .width(1.dp)
                .height(24.dp)
                .background(Color.White.copy(alpha = 0.12f))
        )

        LanguageToggleButton(
            modifier = Modifier
                .align(Alignment.CenterVertically)
                .padding(horizontal = 8.dp)
        )
    }
}
