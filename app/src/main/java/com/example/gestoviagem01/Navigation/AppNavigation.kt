package com.example.gestoviagem01.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.example.gestoviagem01.view.screens.ForgotPasswordScreen
import com.example.gestoviagem01.view.screens.LoginScreen
import com.example.gestoviagem01.view.screens.MenuScreen
import com.example.gestoviagem01.view.screens.RegisterScreen

@Composable
fun AppNavigation() {

    val backStack = remember { mutableStateListOf<Any>(Routes.Login) }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { key ->
            when (key) {
                is Routes.Login -> NavEntry(key) {
                    LoginScreen(
                        onNavigateRegister = { backStack.add(Routes.Register) },
                        onNavigateForgot = { backStack.add(Routes.Forgot) },
                        onNavigateMenu = { email, senha ->
                            backStack.add(Routes.Menu(email, senha))
                        }
                    )
                }

                is Routes.Register -> NavEntry(key) {
                    RegisterScreen({ backStack.removeLastOrNull() })
                }

                is Routes.Forgot -> NavEntry(key) {
                    ForgotPasswordScreen({ backStack.removeLastOrNull() })
                }

                is Routes.Menu -> NavEntry(key) {
                    MenuScreen(
                        email = key.email,
                        senha = key.senha,
                        onBackToLogin = { backStack.add(Routes.Login) },
                        onViagensFeitas = {},
                        onPromocoes = {},
                        onCalendario = {}
                    )
                }

                else -> NavEntry(Unit) { Text("Unknown route") }
            }
        })
}