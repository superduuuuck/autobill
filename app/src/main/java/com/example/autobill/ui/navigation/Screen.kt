package com.example.autobill.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AddAccount : Screen("add_account")
}
