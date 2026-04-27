package com.example.gestoviagem01.view.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gestoviagem01.MyApp
import com.example.gestoviagem01.viewmodel.RegisterViewModel
import com.example.trip.ui.components.EmailField
import com.example.trip.ui.components.InputField
import com.example.trip.ui.components.PasswordField

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    vm: RegisterViewModel = viewModel(
        factory = RegisterViewModel.Factory(
            (LocalContext.current.applicationContext as MyApp).authRepository
        )
    )
) {

    var tentou by remember { mutableStateOf(false) }

    val nome = vm.nome.value
    val email = vm.email.value
    val fone = vm.fone.value
    val senha = vm.senha.value
    val confirmar = vm.confirmarSenha.value
    val erro = vm.erro.value

    val senhaDiferente = senha != confirmar && confirmar.isNotEmpty()
    val formValido = nome.isNotEmpty() && email.isNotEmpty() &&
            fone.isNotEmpty() && senha.isNotEmpty() &&
            confirmar.isNotEmpty() && !senhaDiferente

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

            Text("Criar Conta", style = MaterialTheme.typography.headlineMedium)

            Spacer(modifier = Modifier.height(20.dp))

            InputField(nome, { vm.nome.value = it }, "Nome")
            EmailField(email) { vm.email.value = it }
            InputField(fone, { vm.fone.value = it }, "Telefone")

            PasswordField(senha) { vm.senha.value = it }
            PasswordField(confirmar) { vm.confirmarSenha.value = it }

            if (senhaDiferente) {
                Text("As senhas não coincidem", color = MaterialTheme.colorScheme.error)
            }

            if (erro != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(erro, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    tentou = true
                    if (!formValido) return@Button
                    vm.registrar(onBack)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = formValido && !vm.carregando.value
            ) {
                if (vm.carregando.value) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("Registrar")
                }
            }

            TextButton(onClick = onBack) {
                Text("Voltar")
            }
        }
    }
}