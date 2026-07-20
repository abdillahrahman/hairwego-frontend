package com.app.hairwego.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object History : Screen("history")
    data object HistoryDetail : Screen("history_detail/{faceScanId}") {
        fun createRoute(faceScanId: String) = "history_detail/$faceScanId"
    }
    data object Profile : Screen("profile")
}
