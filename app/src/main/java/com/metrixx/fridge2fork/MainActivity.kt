package com.metrixx.fridge2fork

import  android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.metrixx.fridge2fork.screen.SplashScreen
import com.metrixx.fridge2fork.screen.LoginScreen
import com.metrixx.fridge2fork.screen.DashboardScreen
import com.metrixx.fridge2fork.screen.DashboardUserData // Updated import

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            val userData = remember { mutableStateOf<DashboardUserData?>(null) } // Updated to DashboardUserData

            NavHost(navController = navController, startDestination = "splash") {
                composable("splash") {
                    SplashScreen(onNavigateToLogin = {
                        navController.navigate("login") {
                            popUpTo("splash") { inclusive = true }
                        }
                    })
                }
                composable("login") {
                    LoginScreen(onLoginSuccess = { data ->
                        userData.value = data // Ensure 'data' is DashboardUserData
                        navController.navigate("dashboard") {
                            popUpTo("login") { inclusive = true }
                        }
                    })
                }
                composable("dashboard") {
                    userData.value?.let { data ->
                        DashboardScreen(
                            navController = navController, // Added missing navController parameter
                            userData = data, // 'data' is now DashboardUserData
                            onLogout = {
                                userData.value = null
                                navController.navigate("login") {
                                    popUpTo("dashboard") { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}