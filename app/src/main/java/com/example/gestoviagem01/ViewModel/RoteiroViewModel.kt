package com.example.gestoviagem01.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gestoviagem01.data.repository.RoteiroRepository
import com.example.gestoviagem01.data.repository.ViagemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class RoteiroUiState(
    val destino: String = "",
    val periodo: String = "",
    val interesses: String = "",
    val roteiro: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class RoteiroViewModel(
    private val roteiroRepository: RoteiroRepository,
    private val viagemRepository: ViagemRepository,
    private val viagemId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoteiroUiState())
    val uiState: StateFlow<RoteiroUiState> = _uiState.asStateFlow()

    init {
        if (viagemId > 0) {
            viewModelScope.launch {
                viagemRepository.findById(viagemId)?.let { viagem ->
                    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
                    val periodo = "${sdf.format(Date(viagem.dataInicio))} a ${sdf.format(Date(viagem.dataFim))}"
                    _uiState.update {
                        it.copy(
                            destino = viagem.destino,
                            periodo = periodo,
                            interesses = viagem.descricao
                        )
                    }
                }
            }
        }
    }

    fun onDestinoChange(value: String) = _uiState.update { it.copy(destino = value) }
    fun onPeriodoChange(value: String) = _uiState.update { it.copy(periodo = value) }
    fun onInteressesChange(value: String) = _uiState.update { it.copy(interesses = value) }

    fun gerarRoteiro() {
        val current = _uiState.value
        if (current.destino.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Informe ao menos o destino da viagem.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null, roteiro = null) }

        viewModelScope.launch {
            val prompt = montarPrompt(current)
            roteiroRepository.gerarRoteiro(prompt).fold(
                onSuccess = { texto ->
                    _uiState.update { it.copy(isLoading = false, roteiro = texto) }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = e.message ?: "Erro ao gerar o roteiro.")
                    }
                }
            )
        }
    }

    private fun montarPrompt(state: RoteiroUiState): String = buildString {
        append("Crie um roteiro turístico detalhado, organizado por dias, para a seguinte viagem.\n")
        append("Destino: ${state.destino}\n")
        if (state.periodo.isNotBlank()) append("Período: ${state.periodo}\n")
        if (state.interesses.isNotBlank()) append("Interesses do viajante: ${state.interesses}\n")
        append("\nInclua sugestões de atrações, restaurantes típicos, horários aproximados e dicas práticas. ")
        append("Responda em português do Brasil, de forma clara, amigável e bem organizada.")
    }

    class Factory(
        private val roteiroRepository: RoteiroRepository,
        private val viagemRepository: ViagemRepository,
        private val viagemId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            RoteiroViewModel(roteiroRepository, viagemRepository, viagemId) as T
    }
}

