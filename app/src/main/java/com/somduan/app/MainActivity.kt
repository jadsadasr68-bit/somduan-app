package com.somduan.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme { Surface { SomDuanApp() } }
        }
    }
}

@Composable
fun SomDuanApp(vm: AppViewModel = viewModel()) {
    val nav = rememberNavController()
    val role by vm.role.collectAsState()

    val start = when (role) {
        null -> "login"
        Role.RESIDENT -> "home"
        else -> "staff"
    }

    NavHost(navController = nav, startDestination = start) {
        composable("login") {
            LoginScreen { r, room ->
                vm.login(r, room)
                nav.navigate(if (r == Role.RESIDENT) "home" else "staff") {
                    popUpTo("login") { inclusive = true }
                }
            }
        }
        composable("home") { HomeScreen(vm, nav) }
        composable("create") { CreateTicketScreen(vm, nav) }
        composable("guide") { GuideScreen(nav) }
        composable("history") { HistoryScreen(vm, nav) }
        composable("staff") { StaffScreen(vm, nav) }
        composable("detail/{id}") { entry ->
            DetailScreen(vm, nav, entry.arguments?.getString("id").orEmpty())
        }
    }
}
