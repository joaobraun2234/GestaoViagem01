package com.example.gestoviagem01.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gestoviagem01.data.local.entity.ViagemEntity
import com.example.gestoviagem01.data.repository.ViagemRepository
import com.example.gestoviagem01.session.Session
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MinhasViagensViewModel(private val repository: ViagemRepository) : ViewModel() {

    val viagens: StateFlow<List<ViagemEntity>> = repository
        .observeByUser(Session.userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun deletar(viagem: ViagemEntity) {
        viewModelScope.launch {
            repository.deletar(viagem)
        }
    }

    class Factory(private val repo: ViagemRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            MinhasViagensViewModel(repo) as T
    }
}

