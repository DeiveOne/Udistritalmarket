package com.udistrital.market.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")
    object Home : Screen("home")
    object Publish : Screen("publish")
    object Messages : Screen("messages")
    object Profile : Screen("profile")
    object Transactions : Screen("transactions")
    object Notifications : Screen("notifications")
    object Settings : Screen("settings")
    object Detail : Screen("detail/{articleId}") {
        fun create(id: String) = "detail/$id"
    }
    object Chat : Screen("chat/{articleId}") {
        fun create(id: String) = "chat/$id"
    }
}
