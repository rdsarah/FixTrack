package com.example.fixtrack_final.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.fixtrack_final.navigation.Screen
import com.example.fixtrack_final.ui.theme.DarkText
import com.example.fixtrack_final.ui.theme.EspressoBrown
import com.example.fixtrack_final.ui.theme.MutedText
import com.example.fixtrack_final.ui.theme.WarmBeige
import com.example.fixtrack_final.ui.theme.White

@Composable
fun FixTrackBottomBar(
    currentRoute: String,
    onTabSelected: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        Screen.ResidentHome,
        Screen.ResidentRequests,
        Screen.ResidentAlerts,
        Screen.ResidentProfile
    )

    NavigationBar(
        modifier = modifier,
        containerColor = White,
        contentColor = DarkText
    ) {
        items.forEach { screen ->
            val selected = currentRoute == screen.route
            NavigationBarItem(
                selected = selected,
                onClick = { onTabSelected(screen) },
                icon = {
                    Text(
                        text = when (screen) {
                            Screen.ResidentHome -> "🏠"
                            Screen.ResidentRequests -> "📋"
                            Screen.ResidentAlerts -> "🔔"
                            Screen.ResidentProfile -> "👤"
                            else -> "•"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                label = {
                    Text(
                        text = screen.title,
                        style = MaterialTheme.typography.labelLarge
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = EspressoBrown,
                    selectedTextColor = EspressoBrown,
                    indicatorColor = WarmBeige,
                    unselectedIconColor = MutedText,
                    unselectedTextColor = MutedText
                )
            )
        }
    }
}
