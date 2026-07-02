package com.example.gestoviagem01.navigation

sealed class Routes(val route: String) {
    object Login : Routes("login")
    object Register : Routes("register")
    object Forgot : Routes("forgot")
    object Menu : Routes("menu")
    object NovaViagem : Routes("nova_viagem")
    data class EditarViagem(val id: Long) : Routes("editar_viagem")
    object MinhasViagens : Routes("minhas_viagens")
    object Sobre : Routes("sobre")
    data class Fotos(val viagemId: Long) : Routes("fotos")
    data class Roteiro(val viagemId: Long) : Routes("roteiro")
}