package com.example.gestoviagem01.view.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gestoviagem01.MyApp
import com.example.gestoviagem01.viewmodel.ForgotPasswordViewModel
import com.example.trip.ui.components.EmailField
import com.example.trip.ui.components.PasswordField

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    vm: ForgotPasswordViewModel = viewModel(
        factory = ForgotPasswordViewModel.Factory(
            (LocalContext.current.applicationContext as MyApp).authRepository
        )
    )
) {

    var tentou by remember { mutableStateOf(false) }
    val email = vm.email.value
    val novaSenha = vm.novaSenha.value
    val erro = vm.erro.value
    val erroEmail = tentou && email.isEmpty()
    val erroSenha = tentou && novaSenha.isEmpty()

    val gradient = Brush.verticalGradient(
        listOf(
            Color(0xFF6EC6CA),
            Color(0xFF9FA8DA),
            Color(0xFFF48FB1),
            Color(0xFFFFCC80)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {

            Text("Recuperar Senha", style = MaterialTheme.typography.headlineMedium)

            Spacer(modifier = Modifier.height(24.dp))

            EmailField(email) { vm.email.value = it }

            if (erroEmail) {
                Text("Email obrigatório", color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(12.dp))

            PasswordField(novaSenha) { vm.novaSenha.value = it }

            if (erroSenha) {
                Text("Nova senha obrigatória", color = MaterialTheme.colorScheme.error)
            }

            if (erro != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(erro, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    tentou = true
                    if (email.isEmpty() || novaSenha.isEmpty()) return@Button
                    vm.recuperar(onBack)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !vm.carregando.value
            ) {
                if (vm.carregando.value) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("Enviar")
                }
            }

            TextButton(onClick = onBack) {
                Text("Voltar")
            }
        }
    }
}