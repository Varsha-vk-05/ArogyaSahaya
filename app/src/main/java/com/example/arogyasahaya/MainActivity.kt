package com.example.arogyasahaya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.arogyasahaya.ui.Screen
import com.example.arogyasahaya.ui.components.GradientBackground
import com.example.arogyasahaya.ui.screens.*
import com.example.arogyasahaya.ui.theme.ArogyaSahayaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ArogyaSahayaTheme {
                GradientBackground {
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Splash.route,
                        enterTransition = { fadeIn(animationSpec = tween(500)) },
                        exitTransition = { fadeOut(animationSpec = tween(500)) },
                        popEnterTransition = { fadeIn(animationSpec = tween(500)) },
                        popExitTransition = { fadeOut(animationSpec = tween(500)) }
                    ) {
                        composable(Screen.Splash.route) { SplashScreen(navController) }
                        composable(Screen.Profile.route) { ProfileScreen(navController) }
                        composable(Screen.Dashboard.route) { DashboardScreen(navController) }
                        composable(Screen.PillReminder.route) { PillReminderScreen(navController) }
                        composable(Screen.Asha.route) { AshaScreen(navController) }
                        composable(Screen.Vitals.route) { VitalsScreen(navController) }
                        composable(Screen.Emergency.route) { EmergencyScreen(navController) }
                        composable(Screen.ScanPrescription.route) { AiScanScreen(navController) }
                    }
                }
            }
        }
    }
}
