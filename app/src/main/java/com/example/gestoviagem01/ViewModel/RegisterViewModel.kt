package com.example.gestoviagem01.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gestoviagem01.data.repository.AuthRepository
import kotlinx.coroutines.launch

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var nome = mutableStateOf("")
    var email = mutableStateOf("")
    var fone = mutableStateOf("")
    var senha = mutableStateOf("")
    var confirmarSenha = mutableStateOf("")
    var erro = mutableStateOf<String?>(null)
    var sucesso = mutableStateOf(false)
    var carregando = mutableStateOf(false)

    fun registrar(onSuccess: () -> Unit) {
        viewModelScope.launch {
            carregando.value = true
            erro.value = null
            val result = authRepository.register(
                nome.value, email.value, fone.value, senha.value
            )
            carregando.value = false
            if (result.isSuccess) {
                sucesso.value = true
                onSuccess()
            } else {
                erro.value = result.exceptionOrNull()?.message
            }
        }
    }

    class Factory(private val repo: AuthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            RegisterViewModel(repo) as T
    }
}