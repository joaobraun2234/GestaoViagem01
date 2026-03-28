package com.example.gestoviagem01.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class RegisterViewModel : ViewModel() {

    var nome = mutableStateOf("")
    var email = mutableStateOf("")
    var fone = mutableStateOf("")
    var senha = mutableStateOf("")
    var confirmarSenha = mutableStateOf("")
}