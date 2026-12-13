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
import com.example.fixtrack_final.ui.components.FixTrackBottomBar
import com.example.fixtrack_final.ui.theme.IvoryBackground
import com.example.fixtrack_final.viewmodel.AuthViewModel
import com.example.fixtrack_final.viewmodel.DashboardViewModel
import com.example.fixtrack_final.viewmodel.NewRequestViewModel
import com.example.fixtrack_final.viewmodel.RequestDetailViewModel
import com.example.fixtrack_final.viewmodel.RequestsViewModel
import com.example.fixtrack_final.viewmodel.ResidentAlertsViewModel

@Composable
fun ResidentMainContainerScreen(
    authViewModel: AuthViewModel,
    onLogout: () -> Unit
) {
    val bottomNavController = rememberNavController()
    val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.ResidentHome.route
    val dashboardViewModel: DashboardViewModel = hiltViewModel()

    val showBottomBar = currentRoute in listOf(
        Screen.ResidentHome.route,
        Screen.ResidentRequests.route,
        Screen.ResidentAlerts.route,
        Screen.ResidentProfile.route
    )

    Scaffold(
        containerColor = IvoryBackground,
        bottomBar = {
            if (showBottomBar) {
                FixTrackBottomBar(
                    currentRoute = currentRoute,
                    onTabSelected = { screen ->
                        if (currentRoute != screen.route) {
                            bottomNavController.navigate(screen.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = bottomNavController,
            startDestination = Screen.ResidentHome.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.ResidentHome.route) {
                ResidentHomeScreen(
                    viewModel = dashboardViewModel,
                    onSubmitNewRequestClick = {
                        bottomNavController.navigate(Screen.NewRequest.route)
                    },
                    onRequestClick = { requestId ->
                        bottomNavController.navigate(Screen.RequestDetail.createRoute(requestId))
                    }
                )
            }

            composable(Screen.ResidentRequests.route) {
                val requestsViewModel: RequestsViewModel = hiltViewModel()
                ResidentRequestsScreen(
                    viewModel = requestsViewModel,
                    onSubmitNewRequestClick = {
                        bottomNavController.navigate(Screen.NewRequest.route)
                    },
                    onRequestClick = { requestId ->
                        bottomNavController.navigate(Screen.RequestDetail.createRoute(requestId))
                    }
                )
            }

            composable(Screen.ResidentAlerts.route) {
                val alertsViewModel: ResidentAlertsViewModel = hiltViewModel()
                ResidentAlertsScreen(
                    viewModel = alertsViewModel,
                    onRequestClick = { requestId ->
                        bottomNavController.navigate(Screen.RequestDetail.createRoute(requestId))
                    }
                )
            }

            composable(Screen.ResidentProfile.route) {
                ResidentProfileScreen(
                    dashboardViewModel = dashboardViewModel,
                    authViewModel = authViewModel,
                    onLogout = onLogout
                )
            }

            composable(Screen.NewRequest.route) {
                val newRequestViewModel: NewRequestViewModel = hiltViewModel()
                CreateRequestScreen(
                    viewModel = newRequestViewModel,
                    onNavigateBack = {
                        bottomNavController.popBackStack()
                    },
                    onRequestSubmitted = {
                        bottomNavController.navigate(Screen.ResidentRequests.route) {
                            popUpTo(Screen.ResidentHome.route)
                        }
                    }
                )
            }

            composable(
                route = Screen.RequestDetail.route,
                arguments = listOf(navArgument("requestId") { type = NavType.StringType })
            ) { backStackEntry ->
                val requestId = backStackEntry.arguments?.getString("requestId") ?: ""
                val detailViewModel: RequestDetailViewModel = hiltViewModel()
                RequestDetailScreen(
                    requestId = requestId,
                    viewModel = detailViewModel,
                    onNavigateBack = {
                        bottomNavController.popBackStack()
                    },
                    onTrackRequestClick = { reqId ->
                        bottomNavController.navigate(Screen.TrackRequest.createRoute(reqId))
                    }
                )
            }

            composable(
                route = Screen.TrackRequest.route,
                arguments = listOf(navArgument("requestId") { type = NavType.StringType })
            ) { backStackEntry ->
                val requestId = backStackEntry.arguments?.getString("requestId") ?: ""
                val detailViewModel: RequestDetailViewModel = hiltViewModel()
                TrackRequestScreen(
                    requestId = requestId,
                    viewModel = detailViewModel,
                    onNavigateBack = {
                        bottomNavController.popBackStack()
                    },
                    onViewDetailsClick = { reqId ->
                        bottomNavController.navigate(Screen.RequestDetail.createRoute(reqId)) {
                            popUpTo(Screen.TrackRequest.route) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
