package com.example.gestoviagem01.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gestoviagem01.data.repository.AuthRepository
import com.example.gestoviagem01.session.Session
import kotlinx.coroutines.launch

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var email = mutableStateOf("")
    var senha = mutableStateOf("")
    var erro = mutableStateOf<String?>(null)
    var carregando = mutableStateOf(false)

    fun entrar(onSuccess: () -> Unit) {
        viewModelScope.launch {
            carregando.value = true
            erro.value = null
            val result = authRepository.login(email.value, senha.value)
            carregando.value = false
            if (result.isSuccess) {
                Session.userId = result.getOrNull()?.id ?: 0L
                onSuccess()
            } else {
                erro.value = result.exceptionOrNull()?.message
            }
        }
    }

    class Factory(private val repo: AuthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            LoginViewModel(repo) as T
    }
}