package com.ktt.tracker.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun Root(vm: MainViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val adding by vm.addingAccount.collectAsState()
    when (val s = state) {
        AppState.Loading -> Box(Modifier.fillMaxSize().background(HeaderBrush), Alignment.Center) {
            CircularProgressIndicator(color = Color.White)
        }
        AppState.LoggedOut -> AuthHost(vm, canCancel = false)
        is AppState.LoggedIn -> if (adding) {
            BackHandler { vm.addingAccount.value = false }
            AuthHost(vm, canCancel = true)
        } else AppNav(vm, s)
    }
}

@Composable
private fun AppNav(vm: MainViewModel, s: AppState.LoggedIn) {
    val nav = rememberNavController()
    NavHost(nav, startDestination = "home") {
        composable("home") {
            HomeScreen(vm, s) { id -> nav.navigate("map?id=${id.orEmpty()}") }
        }
        composable(
            "map?id={id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType; defaultValue = "" }),
        ) { entry ->
            MapScreen(vm, entry.arguments?.getString("id").orEmpty().ifEmpty { null }) { nav.popBackStack() }
        }
    }
}
