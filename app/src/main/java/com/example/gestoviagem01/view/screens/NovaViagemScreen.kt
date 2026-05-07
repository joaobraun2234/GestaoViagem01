package com.example.gestoviagem01.view.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gestoviagem01.MyApp
import com.example.gestoviagem01.session.Session
import com.example.gestoviagem01.viewmodel.NovaViagemViewModel
import com.example.gestoviagem01.viewmodel.TipoViagem
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NovaViagemScreen(
    onBack: () -> Unit,
    viagemId: Long = 0L,
    vm: NovaViagemViewModel = viewModel(
        factory = NovaViagemViewModel.Factory(
            (LocalContext.current.applicationContext as MyApp).viagemRepository
        )
    )
) {

    val gradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF7ED6DF),
            Color(0xFFE8A1C4),
            Color(0xFFF6C177)
        )
    )

    val isEditing = viagemId != 0L

    LaunchedEffect(Unit) {
        if (isEditing) {
            vm.carregarViagem(viagemId)
        } else if (
            vm.userId.value.isBlank() &&
            Session.userId != 0L
        ) {
            vm.userId.value = Session.userId.toString()
        }
    }

    val dateFormatter = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    }

    var showDatePickerInicio by remember {
        mutableStateOf(false)
    }

    var showDatePickerFim by remember {
        mutableStateOf(false)
    }

    val datePickerStateInicio = rememberDatePickerState(
        initialSelectedDateMillis = vm.dataInicio.value
    )

    val datePickerStateFim = rememberDatePickerState(
        initialSelectedDateMillis = vm.dataFim.value
    )

    if (showDatePickerInicio) {

        DatePickerDialog(
            onDismissRequest = {
                showDatePickerInicio = false
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        vm.dataInicio.value =
                            datePickerStateInicio.selectedDateMillis

                        showDatePickerInicio = false
                    }
                ) {
                    Text("OK")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePickerInicio = false
                    }
                ) {
                    Text("Cancelar")
                }
            }

        ) {
            DatePicker(state = datePickerStateInicio)
        }
    }

    if (showDatePickerFim) {

        DatePickerDialog(
            onDismissRequest = {
                showDatePickerFim = false
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        vm.dataFim.value =
                            datePickerStateFim.selectedDateMillis

                        showDatePickerFim = false
                    }
                ) {
                    Text("OK")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePickerFim = false
                    }
                ) {
                    Text("Cancelar")
                }
            }

        ) {
            DatePicker(state = datePickerStateFim)
        }
    }

    Scaffold(

        containerColor = Color.Transparent,

        topBar = {

            TopAppBar(

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                ),

                title = {
                    Text(
                        if (isEditing)
                            "Editar Viagem ✏️"
                        else
                            "Nova Viagem ✈️"
                    )
                },

                navigationIcon = {
                    IconButton(onClick = onBack) {

                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                }
            )
        }

    ) { innerPadding ->

        Column(

            modifier = Modifier
                .fillMaxSize()

                .background(gradient)

                .padding(innerPadding)

                .padding(
                    horizontal = 24.dp,
                    vertical = 16.dp
                )

                .verticalScroll(rememberScrollState()),

            verticalArrangement = Arrangement.spacedBy(12.dp)

        ) {

            OutlinedTextField(
                value = vm.destino.value,

                onValueChange = {
                    vm.destino.value = it
                },

                label = {
                    Text("Destino *")
                },

                modifier = Modifier.fillMaxWidth(),

                isError = vm.erroDestino,

                singleLine = true
            )

            if (vm.erroDestino) {

                Text(
                    "Destino é obrigatório",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelSmall
                )
            }

            Text(
                "Tipo *",
                style = MaterialTheme.typography.labelLarge
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                TipoViagem.entries.forEach { tipo ->

                    Row(
                        verticalAlignment = Alignment.CenterVertically,

                        modifier = Modifier.padding(
                            end = 16.dp
                        )
                    ) {

                        RadioButton(
                            selected = vm.tipo.value == tipo,

                            onClick = {
                                vm.tipo.value = tipo
                            }
                        )

                        Text(tipo.label)
                    }
                }
            }

            OutlinedTextField(

                value = vm.dataInicio.value?.let {
                    dateFormatter.format(Date(it))
                } ?: "",

                onValueChange = {},

                readOnly = true,

                label = {
                    Text("Data Início *")
                },

                trailingIcon = {

                    IconButton(
                        onClick = {
                            showDatePickerInicio = true
                        }
                    ) {

                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = "Selecionar data início"
                        )
                    }
                },

                modifier = Modifier.fillMaxWidth(),

                isError = vm.erroDataInicio
            )

            if (vm.erroDataInicio) {

                Text(
                    "Data de início é obrigatória",

                    color = MaterialTheme.colorScheme.error,

                    style = MaterialTheme.typography.labelSmall
                )
            }

            OutlinedTextField(

                value = vm.dataFim.value?.let {
                    dateFormatter.format(Date(it))
                } ?: "",

                onValueChange = {},

                readOnly = true,

                label = {
                    Text("Data Fim *")
                },

                trailingIcon = {

                    IconButton(
                        onClick = {
                            showDatePickerFim = true
                        }
                    ) {

                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = "Selecionar data fim"
                        )
                    }
                },

                modifier = Modifier.fillMaxWidth(),

                isError = vm.erroDataFim ||
                        vm.erroDataFimAnterior
            )

            if (vm.erroDataFim) {

                Text(
                    "Data de fim é obrigatória",

                    color = MaterialTheme.colorScheme.error,

                    style = MaterialTheme.typography.labelSmall
                )

            } else if (vm.erroDataFimAnterior) {

                Text(
                    "Data de fim deve ser posterior à data de início",

                    color = MaterialTheme.colorScheme.error,

                    style = MaterialTheme.typography.labelSmall
                )
            }

            OutlinedTextField(

                value = vm.orcamento.value,

                onValueChange = {
                    vm.orcamento.value = it
                },

                label = {
                    Text("Orçamento (R$) *")
                },

                modifier = Modifier.fillMaxWidth(),

                isError = vm.erroOrcamento,

                singleLine = true,

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),

                prefix = {
                    Text("R$ ")
                }
            )

            if (vm.erroOrcamento) {

                Text(
                    "Orçamento é obrigatório e deve ser um número válido",

                    color = MaterialTheme.colorScheme.error,

                    style = MaterialTheme.typography.labelSmall
                )
            }

            OutlinedTextField(

                value = vm.userId.value,

                onValueChange = {
                    vm.userId.value = it
                },

                label = {
                    Text("ID do Usuário *")
                },

                modifier = Modifier.fillMaxWidth(),

                isError = vm.erroUserId,

                singleLine = true,

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                )
            )

            if (vm.erroUserId) {

                Text(
                    "ID do Usuário é obrigatório e deve ser um número",

                    color = MaterialTheme.colorScheme.error,

                    style = MaterialTheme.typography.labelSmall
                )
            }

            OutlinedTextField(

                value = vm.descricao.value,

                onValueChange = {
                    vm.descricao.value = it
                },

                label = {
                    Text("Descrição *")
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),

                isError = vm.erroDescricao,

                maxLines = 5
            )

            if (vm.erroDescricao) {

                Text(
                    "Descrição é obrigatória",

                    color = MaterialTheme.colorScheme.error,

                    style = MaterialTheme.typography.labelSmall
                )
            }

            if (vm.erro.value != null) {

                Text(
                    vm.erro.value!!,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(

                onClick = {
                    vm.salvar(onBack)
                },

                modifier = Modifier.fillMaxWidth(),

                enabled = !vm.carregando.value

            ) {

                if (vm.carregando.value) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp)
                    )

                } else {

                    Text(
                        if (isEditing)
                            "Salvar Alterações"
                        else
                            "Salvar Viagem"
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )
        }
    }
}