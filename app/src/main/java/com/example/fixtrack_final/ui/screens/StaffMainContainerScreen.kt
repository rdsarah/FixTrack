package com.example.fixtrack_final.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.fixtrack_final.navigation.Screen
import com.example.fixtrack_final.ui.components.StaffBottomBar
import com.example.fixtrack_final.ui.theme.Ivory
import com.example.fixtrack_final.viewmodel.AuthViewModel
import com.example.fixtrack_final.viewmodel.RequestDetailViewModel
import com.example.fixtrack_final.viewmodel.StaffDashboardViewModel
import com.example.fixtrack_final.viewmodel.StaffHistoryViewModel
import com.example.fixtrack_final.viewmodel.StaffTasksViewModel

@Composable
fun StaffMainContainerScreen(
    authViewModel: AuthViewModel,
    onLogout: () -> Unit
) {
    val bottomNavController = rememberNavController()
    val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.StaffDashboard.route
    val staffDashboardViewModel: StaffDashboardViewModel = hiltViewModel()
    val staffTasksViewModel: StaffTasksViewModel = hiltViewModel()
    val staffHistoryViewModel: StaffHistoryViewModel = hiltViewModel()

    val showBottomBar = currentRoute in listOf(
        Screen.StaffDashboard.route,
        Screen.StaffTasks.route,
        Screen.StaffTaskHistory.route,
        Screen.StaffProfile.route
    )

    Scaffold(
        containerColor = Ivory,
        bottomBar = {
            if (showBottomBar) {
                StaffBottomBar(
                    currentRoute = currentRoute,
                    onTabSelected = { screen ->
                        if (currentRoute != screen.route) {
                            bottomNavController.navigate(screen.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = (screen.route != Screen.StaffDashboard.route)
                                }
                                launchSingleTop = true
                                restoreState = (screen.route != Screen.StaffDashboard.route)
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = bottomNavController,
            startDestination = Screen.StaffDashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.StaffDashboard.route) {
                StaffDashboardScreen(
                    viewModel = staffDashboardViewModel,
                    onViewAllTasksClick = {
                        bottomNavController.navigate(Screen.StaffTasks.route) {
                            popUpTo(bottomNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onTaskClick = { requestId ->
                        bottomNavController.navigate(Screen.StaffTaskDetail.createRoute(requestId))
                    }
                )
            }

            composable(Screen.StaffTasks.route) {
                StaffTasksScreen(
                    viewModel = staffTasksViewModel,
                    onTaskClick = { requestId ->
                        bottomNavController.navigate(Screen.StaffTaskDetail.createRoute(requestId))
                    }
                )
            }

            composable(Screen.StaffTaskHistory.route) {
                StaffTaskHistoryScreen(
                    viewModel = staffHistoryViewModel,
                    onTaskClick = { requestId ->
                        bottomNavController.navigate(Screen.StaffTaskDetail.createRoute(requestId))
                    }
                )
            }

            composable(Screen.StaffProfile.route) {
                StaffProfileScreen(
                    authViewModel = authViewModel,
                    onLogout = onLogout
                )
            }

            composable(
                route = Screen.StaffTaskDetail.route,
                arguments = listOf(navArgument("requestId") { type = NavType.StringType })
            ) { backStackEntry ->
                val requestId = backStackEntry.arguments?.getString("requestId") ?: ""
                val detailViewModel: RequestDetailViewModel = hiltViewModel()
                StaffTaskDetailScreen(
                    requestId = requestId,
                    viewModel = detailViewModel,
                    onNavigateBack = { bottomNavController.popBackStack() },
                    onUpdateStatusClick = { reqId ->
                        bottomNavController.navigate(Screen.StaffUpdateStatus.createRoute(reqId))
                    }
                )
            }

            composable(
                route = Screen.StaffUpdateStatus.route,
                arguments = listOf(navArgument("requestId") { type = NavType.StringType })
            ) { backStackEntry ->
                val requestId = backStackEntry.arguments?.getString("requestId") ?: ""
                val detailViewModel: RequestDetailViewModel = hiltViewModel()
                StaffUpdateStatusScreen(
                    requestId = requestId,
                    viewModel = detailViewModel,
                    onNavigateBack = { bottomNavController.popBackStack() },
                    onProceedToComplete = { reqId ->
                        bottomNavController.navigate(Screen.StaffCompleteTask.createRoute(reqId))
                    }
                )
            }

            composable(
                route = Screen.StaffCompleteTask.route,
                arguments = listOf(navArgument("requestId") { type = NavType.StringType })
            ) { backStackEntry ->
                val requestId = backStackEntry.arguments?.getString("requestId") ?: ""
                val detailViewModel: RequestDetailViewModel = hiltViewModel()
                StaffCompleteTaskScreen(
                    requestId = requestId,
                    viewModel = detailViewModel,
                    onNavigateBack = { bottomNavController.popBackStack() },
                    onTaskCompleted = {
                        bottomNavController.navigate(Screen.StaffTasks.route) {
                            popUpTo(bottomNavController.graph.findStartDestination().id) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
