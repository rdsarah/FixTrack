package com.example.fixtrack_final.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.fixtrack_final.ui.screens.LoginScreen
import com.example.fixtrack_final.ui.screens.RegisterScreen
import com.example.fixtrack_final.ui.screens.ResidentMainContainerScreen
import com.example.fixtrack_final.ui.screens.StaffLoginScreen
import com.example.fixtrack_final.ui.screens.StaffMainContainerScreen
import com.example.fixtrack_final.viewmodel.AuthViewModel
import com.example.fixtrack_final.viewmodel.LoginViewModel
import com.example.fixtrack_final.viewmodel.RegisterViewModel

@Composable
fun FixTrackNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
    val userRole by authViewModel.userRole.collectAsState()

    val startDestination = when {
        isLoggedIn && userRole.equals("STAFF", ignoreCase = true) -> Screen.StaffMain.route
        isLoggedIn -> Screen.ResidentMain.route
        else -> Screen.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Login.route) {
            val loginViewModel: LoginViewModel = hiltViewModel()
            if (isLoggedIn && userRole.equals("RESIDENT", ignoreCase = true)) {
                LaunchedEffect(Unit) {
                    navController.navigate(Screen.ResidentMain.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            } else if (isLoggedIn && userRole.equals("STAFF", ignoreCase = true)) {
                LaunchedEffect(Unit) {
                    navController.navigate(Screen.StaffMain.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            } else {
                LoginScreen(
                    viewModel = loginViewModel,
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    },
                    onNavigateToStaffLogin = {
                        navController.navigate(Screen.StaffLogin.route)
                    },
                    onLoginSuccess = {
                        navController.navigate(Screen.ResidentMain.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable(Screen.StaffLogin.route) {
            val loginViewModel: LoginViewModel = hiltViewModel()
            if (isLoggedIn && userRole.equals("STAFF", ignoreCase = true)) {
                LaunchedEffect(Unit) {
                    navController.navigate(Screen.StaffMain.route) {
                        popUpTo(Screen.StaffLogin.route) { inclusive = true }
                    }
                }
            } else if (isLoggedIn && userRole.equals("RESIDENT", ignoreCase = true)) {
                LaunchedEffect(Unit) {
                    navController.navigate(Screen.ResidentMain.route) {
                        popUpTo(Screen.StaffLogin.route) { inclusive = true }
                    }
                }
            } else {
                StaffLoginScreen(
                    viewModel = loginViewModel,
                    onNavigateToResidentLogin = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.StaffLogin.route) { inclusive = true }
                        }
                    },
                    onLoginSuccess = {
                        navController.navigate(Screen.StaffMain.route) {
                            popUpTo(Screen.StaffLogin.route) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable(Screen.Register.route) {
            val registerViewModel: RegisterViewModel = hiltViewModel()
            RegisterScreen(
                viewModel = registerViewModel,
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.ResidentMain.route) {
            if (isLoggedIn && userRole.equals("STAFF", ignoreCase = true)) {
                // Guard: Staff cannot access Resident Main -> redirect to Staff Main
                LaunchedEffect(Unit) {
                    navController.navigate(Screen.StaffMain.route) {
                        popUpTo(Screen.ResidentMain.route) { inclusive = true }
                    }
                }
            } else {
                ResidentMainContainerScreen(
                    authViewModel = authViewModel,
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.ResidentMain.route) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable(Screen.StaffMain.route) {
            if (isLoggedIn && userRole.equals("RESIDENT", ignoreCase = true)) {
                // Guard: Resident cannot access Staff Main -> redirect to Resident Main
                LaunchedEffect(Unit) {
                    navController.navigate(Screen.ResidentMain.route) {
                        popUpTo(Screen.StaffMain.route) { inclusive = true }
                    }
                }
            } else {
                StaffMainContainerScreen(
                    authViewModel = authViewModel,
                    onLogout = {
                        navController.navigate(Screen.StaffLogin.route) {
                            popUpTo(Screen.StaffMain.route) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
