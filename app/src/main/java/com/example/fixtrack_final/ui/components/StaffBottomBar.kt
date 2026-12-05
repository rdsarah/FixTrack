package com.example.fixtrack_final.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.fixtrack_final.navigation.Screen
import com.example.fixtrack_final.ui.theme.Beige
import com.example.fixtrack_final.ui.theme.DarkText
import com.example.fixtrack_final.ui.theme.Espresso
import com.example.fixtrack_final.ui.theme.MutedText
import com.example.fixtrack_final.ui.theme.White

@Composable
fun StaffBottomBar(
    currentRoute: String,
    onTabSelected: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        Screen.StaffDashboard,
        Screen.StaffTasks,
        Screen.StaffTaskHistory,
        Screen.StaffProfile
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
                            Screen.StaffDashboard -> "🏠"
                            Screen.StaffTasks -> "🔧"
                            Screen.StaffTaskHistory -> "📜"
                            Screen.StaffProfile -> "👤"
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
                    selectedIconColor = Espresso,
                    selectedTextColor = Espresso,
                    indicatorColor = Beige,
                    unselectedIconColor = MutedText,
                    unselectedTextColor = MutedText
                )
            )
        }
    }
}
