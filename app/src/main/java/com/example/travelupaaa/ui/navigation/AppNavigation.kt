package com.example.travelupaaa.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.*
import com.example.travelupaaa.ui.greeting.GreetingScreen
import com.example.travelupaaa.ui.home.RekomendasiTempatScreen
import com.example.travelupaaa.ui.login.LoginScreen
import com.example.travelupaaa.ui.navigation.Screen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

@Composable
fun AppNavigation(currentUser: FirebaseUser?) {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination =
            if (currentUser != null)
                Screen.RekomendasiTempat.route
            else
                Screen.Login.route
    ) {
        // GREETING
        composable(Screen.Greeting.route) {
            GreetingScreen(
                onStart = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Greeting.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.RekomendasiTempat.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.RekomendasiTempat.route) {
            RekomendasiTempatScreen(
                onLogout = {
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate(Screen.Greeting.route) {
                        popUpTo(0) {
                            inclusive = true
                        }
                    }
                }
            )
        }
    }
}
