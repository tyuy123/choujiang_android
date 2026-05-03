package com.lottery.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.lottery.app.data.model.LotteryType
import com.lottery.app.ui.screens.GridLotteryScreen
import com.lottery.app.ui.screens.HomeScreen
import com.lottery.app.ui.screens.LoginScreen
import com.lottery.app.ui.screens.LotteryWheelScreen
import com.lottery.app.ui.screens.RegisterScreen
import com.lottery.app.ui.viewmodel.MainViewModel
import com.google.gson.Gson
import android.net.Uri

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")
    object Home : Screen("home")
    object LotteryWheel : Screen("lottery_wheel/{lotteryTypeJson}") {
        fun createRoute(lotteryType: LotteryType?): String {
            val json = if (lotteryType != null) {
                Uri.encode(Gson().toJson(lotteryType))
            } else {
                ""
            }
            return "lottery_wheel/$json"
        }
    }
    object GridLottery : Screen("grid_lottery/{lotteryTypeJson}") {
        fun createRoute(lotteryType: LotteryType?): String {
            val json = if (lotteryType != null) {
                Uri.encode(Gson().toJson(lotteryType))
            } else {
                ""
            }
            return "grid_lottery/$json"
        }
    }
}

fun getLotteryRoute(lotteryType: LotteryType): String {
    return when (lotteryType.typeCode.lowercase()) {
        "grid" -> Screen.GridLottery.createRoute(lotteryType)
        else -> Screen.LotteryWheel.createRoute(lotteryType)
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = hiltViewModel()
) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle(initialValue = false)
    val startDestination by viewModel.startDestination.collectAsStateWithLifecycle(initialValue = Screen.Login.route)
    
    LaunchedEffect(isLoggedIn) {
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        if (isLoggedIn && currentRoute != Screen.Home.route && 
            currentRoute != Screen.LotteryWheel.route && 
            currentRoute != Screen.GridLottery.route) {
            navController.navigate(Screen.Home.route) {
                popUpTo(navController.graph.id) {
                    inclusive = true
                }
            }
        } else if (!isLoggedIn && currentRoute == Screen.Home.route) {
            navController.navigate(Screen.Login.route) {
                popUpTo(navController.graph.id) {
                    inclusive = true
                }
            }
        }
    }
    
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onNavigateToForgotPassword = {
                    navController.navigate(Screen.ForgotPassword.route)
                }
            )
        }
        
        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Register.route) {
                            inclusive = true
                        }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Home.route) {
            HomeScreen(
                onLogout = {
                    viewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }
                    }
                },
                onLotteryTypeClick = { lotteryType ->
                    navController.navigate(getLotteryRoute(lotteryType))
                }
            )
        }
        
        composable(
            route = Screen.LotteryWheel.route,
            arguments = listOf(
                navArgument("lotteryTypeJson") { nullable = true }
            )
        ) { backStackEntry ->
            val lotteryTypeJson = backStackEntry.arguments?.getString("lotteryTypeJson")
            val lotteryType = if (!lotteryTypeJson.isNullOrEmpty()) {
                try {
                    val decoded = Uri.decode(lotteryTypeJson)
                    Gson().fromJson(decoded, LotteryType::class.java)
                } catch (e: Exception) {
                    null
                }
            } else {
                null
            }
            
            LotteryWheelScreen(
                lotteryType = lotteryType,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Screen.GridLottery.route,
            arguments = listOf(
                navArgument("lotteryTypeJson") { nullable = true }
            )
        ) { backStackEntry ->
            val lotteryTypeJson = backStackEntry.arguments?.getString("lotteryTypeJson")
            val lotteryType = if (!lotteryTypeJson.isNullOrEmpty()) {
                try {
                    val decoded = Uri.decode(lotteryTypeJson)
                    Gson().fromJson(decoded, LotteryType::class.java)
                } catch (e: Exception) {
                    null
                }
            } else {
                null
            }
            
            GridLotteryScreen(
                lotteryType = lotteryType,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
