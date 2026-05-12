package com.example.arogyasahaya.ui

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Profile : Screen("profile")
    object Dashboard : Screen("dashboard")
    object PillReminder : Screen("pill_reminder")
    object Asha : Screen("asha")
    object Vitals : Screen("vitals")
    object Emergency : Screen("emergency")
    object ScanPrescription : Screen("scan_prescription")
}
