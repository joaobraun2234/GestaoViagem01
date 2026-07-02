package com.example.gestoviagem01.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gestoviagem01.data.local.entity.FotoEntity
import com.example.gestoviagem01.data.repository.FotosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FotosUiState(
    val fotos: List<FotoEntity> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class FotosViewModel(
    private val fotosRepository: FotosRepository,
    val viagemId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(FotosUiState())
    val uiState: StateFlow<FotosUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            fotosRepository.observeByViagem(viagemId)
                .collect { fotos ->
                    _uiState.update { it.copy(fotos = fotos) }
                }
        }
    }

    fun adicionarFoto(uri: String) {
        viewModelScope.launch {
            fotosRepository.salvar(FotoEntity(viagemId = viagemId, uri = uri))
        }
    }

    fun deletarFoto(foto: FotoEntity) {
        viewModelScope.launch {
            fotosRepository.deletar(foto)
        }
    }

    class Factory(
        private val fotosRepository: FotosRepository,
        private val viagemId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            FotosViewModel(fotosRepository, viagemId) as T
    }
}

