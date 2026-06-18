package com.example.autobill.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.autobill.ui.screen.addaccount.AddAccountScreen
import com.example.autobill.ui.screen.home.HomeScreen

@Composable
fun AppNavGraph() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) { HomeScreen(onAddAccount = { nav.navigate(Screen.AddAccount.route) }) }
        composable(Screen.AddAccount.route) { AddAccountScreen(onDone = { nav.popBackStack() }) }
    }
}
