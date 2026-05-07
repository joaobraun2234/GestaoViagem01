package com.example.gestoviagem01.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gestoviagem01.data.local.entity.ViagemEntity
import com.example.gestoviagem01.data.repository.ViagemRepository
import kotlinx.coroutines.launch

enum class TipoViagem(val label: String) {
    LAZER("Lazer"),
    NEGOCIOS("Negócios")
}

class NovaViagemViewModel(private val repository: ViagemRepository) : ViewModel() {

    private var viagemId: Long = 0L

    var destino = mutableStateOf("")
    var tipo = mutableStateOf(TipoViagem.LAZER)
    var dataInicio = mutableStateOf<Long?>(null)
    var dataFim = mutableStateOf<Long?>(null)
    var orcamento = mutableStateOf("")
    var userId = mutableStateOf("")
    var descricao = mutableStateOf("")

    var erro = mutableStateOf<String?>(null)
    var carregando = mutableStateOf(false)
    var salvoComSucesso = mutableStateOf(false)

    // Validation flags (shown after submit attempt)
    var tentou = mutableStateOf(false)

    val erroDestino get() = tentou.value && destino.value.isBlank()
    val erroDataInicio get() = tentou.value && dataInicio.value == null
    val erroDataFim get() = tentou.value && dataFim.value == null
    val erroDataFimAnterior get() = dataInicio.value != null && dataFim.value != null
            && dataFim.value!! < dataInicio.value!!
    val erroOrcamento get() = tentou.value && (orcamento.value.isBlank() || orcamento.value.toDoubleOrNull() == null)
    val erroUserId get() = tentou.value && (userId.value.isBlank() || userId.value.toLongOrNull() == null)
    val erroDescricao get() = tentou.value && descricao.value.isBlank()

    val formValido get() = destino.value.isNotBlank()
            && dataInicio.value != null
            && dataFim.value != null
            && dataFim.value!! >= dataInicio.value!!
            && orcamento.value.toDoubleOrNull() != null
            && userId.value.toLongOrNull() != null
            && descricao.value.isNotBlank()

    fun carregarViagem(id: Long) {
        if (id == 0L || viagemId == id) return
        viagemId = id
        viewModelScope.launch {
            val v = repository.findById(id) ?: return@launch
            destino.value = v.destino
            tipo.value = TipoViagem.entries.firstOrNull { it.name == v.tipo } ?: TipoViagem.LAZER
            dataInicio.value = v.dataInicio
            dataFim.value = v.dataFim
            orcamento.value = v.orcamento.toString()
            userId.value = v.userId.toString()
            descricao.value = v.descricao
        }
    }

    fun salvar(onSuccess: () -> Unit) {
        tentou.value = true
        if (!formValido) return
        viewModelScope.launch {
            carregando.value = true
            erro.value = null
            val viagem = ViagemEntity(
                id = viagemId,
                destino = destino.value.trim(),
                tipo = tipo.value.name,
                dataInicio = dataInicio.value!!,
                dataFim = dataFim.value!!,
                orcamento = orcamento.value.toDouble(),
                userId = userId.value.toLong(),
                descricao = descricao.value.trim()
            )
            val result = repository.salvar(viagem)
            carregando.value = false
            if (result.isSuccess) {
                salvoComSucesso.value = true
                onSuccess()
            } else {
                erro.value = result.exceptionOrNull()?.message ?: "Erro ao salvar viagem"
            }
        }
    }

    class Factory(private val repo: ViagemRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            NovaViagemViewModel(repo) as T
    }
}

