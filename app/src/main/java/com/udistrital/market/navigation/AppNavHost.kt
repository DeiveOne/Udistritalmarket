package com.udistrital.market.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.udistrital.market.R
import com.udistrital.market.ui.screens.*
import com.udistrital.market.ui.theme.Green
import com.udistrital.market.ui.theme.GreenLight

private data class BottomTab(val route: String, val label: Int, val icon: ImageVector)

private val tabs = listOf(
    BottomTab(Screen.Home.route, R.string.nav_home, Icons.Filled.Home),
    BottomTab(Screen.Publish.route, R.string.nav_publish, Icons.Filled.AddCircleOutline),
    BottomTab(Screen.Messages.route, R.string.nav_messages, Icons.Filled.ChatBubbleOutline),
    BottomTab(Screen.Profile.route, R.string.nav_profile, Icons.Filled.PersonOutline)
)

private fun NavHostController.goToTab(route: String) {
    navigate(route) {
        popUpTo(Screen.Home.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun AppNavHost() {
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    val articleArg = listOf(navArgument("articleId") { type = NavType.StringType })

    Scaffold(
        bottomBar = {
            if (route in tabs.map { it.route }) {
                NavigationBar(containerColor = Color.White) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = { nav.goToTab(tab.route) },
                            icon = { Icon(tab.icon, null) },
                            label = { Text(stringResource(tab.label)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Green,
                                selectedTextColor = Green,
                                indicatorColor = GreenLight
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(nav, startDestination = Screen.Login.route, modifier = Modifier.padding(padding)) {

            composable(Screen.Login.route) {
                LoginScreen(
                    onLogin = {
                        nav.navigate(Screen.Home.route) { popUpTo(Screen.Login.route) { inclusive = true } }
                    },
                    onRegister = { nav.navigate(Screen.Register.route) },
                    onForgot = { nav.navigate(Screen.ForgotPassword.route) }
                )
            }
            composable(Screen.Register.route) {
                RegisterScreen(
                    onBack = { nav.popBackStack() },
                    onDone = {
                        nav.navigate(Screen.Home.route) { popUpTo(Screen.Login.route) { inclusive = true } }
                    }
                )
            }
            composable(Screen.ForgotPassword.route) {
                ForgotPasswordScreen(onBack = { nav.popBackStack() })
            }

            composable(Screen.Home.route) {
                HomeScreen(
                    onArticle = { nav.navigate(Screen.Detail.create(it)) },
                    onNotifications = { nav.navigate(Screen.Notifications.route) }
                )
            }
            composable(Screen.Detail.route, articleArg) { entry ->
                val id = entry.arguments?.getString("articleId").orEmpty()
                DetailScreen(
                    articleId = id,
                    onBack = { nav.popBackStack() },
                    onContact = { nav.navigate(Screen.Chat.create(id)) }
                )
            }
            composable(Screen.Publish.route) {
                PublishScreen(onPublished = { nav.goToTab(Screen.Home.route) })
            }
            composable(Screen.Messages.route) {
                MessagesScreen(onChat = { nav.navigate(Screen.Chat.create(it)) })
            }
            composable(Screen.Chat.route, articleArg) { entry ->
                ChatScreen(
                    articleId = entry.arguments?.getString("articleId").orEmpty(),
                    onBack = { nav.popBackStack() }
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    onArticle = { nav.navigate(Screen.Detail.create(it)) },
                    onTransactions = { nav.navigate(Screen.Transactions.route) },
                    onSettings = { nav.navigate(Screen.Settings.route) }
                )
            }
            composable(Screen.Transactions.route) {
                TransactionsScreen(onBack = { nav.popBackStack() })
            }
            composable(Screen.Notifications.route) {
                NotificationsScreen(onBack = { nav.popBackStack() })
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onBack = { nav.popBackStack() },
                    onLogout = {
                        nav.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } }
                    }
                )
            }
        }
    }
}
