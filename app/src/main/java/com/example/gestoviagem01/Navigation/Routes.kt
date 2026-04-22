package com.example.gestoviagem01.navigation

sealed class Routes(val route: String) {
    object Login : Routes("login")
    object Register : Routes("register")
    object Forgot : Routes("forgot")
    data class Menu(val email: String, val senha: String) : Routes("menu/$email/$senha")
}