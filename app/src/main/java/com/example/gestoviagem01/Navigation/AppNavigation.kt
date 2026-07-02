package com.example.gestoviagem01.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.example.gestoviagem01.view.screens.ForgotPasswordScreen
import com.example.gestoviagem01.view.screens.FotosScreen
import com.example.gestoviagem01.view.screens.LoginScreen
import com.example.gestoviagem01.view.screens.MenuScreen
import com.example.gestoviagem01.view.screens.MinhasViagensScreen
import com.example.gestoviagem01.view.screens.NovaViagemScreen
import com.example.gestoviagem01.view.screens.RegisterScreen
import com.example.gestoviagem01.view.screens.RoteiroScreen
import com.example.gestoviagem01.view.screens.SobreScreen

@Composable
fun AppNavigation() {

    val backStack = remember { mutableStateListOf<Any>(Routes.Login) }
    val activity = LocalActivity.current

    NavDisplay(
        backStack = backStack,
        onBack = {
            if (backStack.size <= 1) {
                activity?.finish()
            } else {
                backStack.removeLastOrNull()
            }
        },
        entryProvider = { key ->
            when (key) {
                is Routes.Login -> NavEntry(key) {
                    LoginScreen(
                        { backStack.add(Routes.Register) },
                        { backStack.add(Routes.Forgot) },
                        {
                            backStack.clear()
                            backStack.add(Routes.Menu)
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
                        onBackToLogin = {
                            backStack.clear()
                            backStack.add(Routes.Login)
                        },
                        onNovaViagem = { backStack.add(Routes.NovaViagem) },
                        onMinhasViagens = { backStack.add(Routes.MinhasViagens) },
                        onSobre = { backStack.add(Routes.Sobre) },
                        onFotos = { viagemId -> backStack.add(Routes.Fotos(viagemId)) },
                        onRoteiro = { viagemId -> backStack.add(Routes.Roteiro(viagemId)) }
                    )
                }

                is Routes.NovaViagem -> NavEntry(key) {
                    NovaViagemScreen(onBack = { backStack.removeLastOrNull() })
                }

                is Routes.EditarViagem -> NavEntry(key) {
                    NovaViagemScreen(
                        onBack = { backStack.removeLastOrNull() },
                        viagemId = key.id
                    )
                }

                is Routes.MinhasViagens -> NavEntry(key) {
                    MinhasViagensScreen(
                        onBack = { backStack.removeLastOrNull() },
                        onEditar = { id -> backStack.add(Routes.EditarViagem(id)) }
                    )
                }

                is Routes.Sobre -> NavEntry(key) {
                    SobreScreen({ backStack.removeLastOrNull() })
                }

                is Routes.Fotos -> NavEntry(key) {
                    FotosScreen(
                        viagemId = key.viagemId,
                        onBack = { backStack.removeLastOrNull() }
                    )
                }

                is Routes.Roteiro -> NavEntry(key) {
                    RoteiroScreen(
                        viagemId = key.viagemId,
                        onBack = { backStack.removeLastOrNull() }
                    )
                }

                else -> NavEntry(Unit) { Text("Unknown route") }
            }
        })
}