package com.example.gestoviagem01.view.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gestoviagem01.MyApp
import com.example.gestoviagem01.data.local.entity.ViagemEntity
import com.example.gestoviagem01.viewmodel.MinhasViagensViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MinhasViagensScreen(
    onBack: () -> Unit,
    onEditar: (Long) -> Unit = {},
    vm: MinhasViagensViewModel = viewModel(
        factory = MinhasViagensViewModel.Factory(
            (LocalContext.current.applicationContext as MyApp).viagemRepository
        )
    )
) {

    val viagens by vm.viagens.collectAsStateWithLifecycle()

    val gradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF7ED6DF),
            Color(0xFFE8A1C4),
            Color(0xFFF6C177)
        )
    )

    Scaffold(

        containerColor = Color.Transparent,

        topBar = {

            TopAppBar(

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                ),

                title = {
                    Text("Minhas Viagens 🧳")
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

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(innerPadding)
        ) {

            if (viagens.isEmpty()) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        "Nenhuma viagem cadastrada ainda 🧳",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

            } else {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {

                    items(
                        items = viagens,
                        key = { it.id }
                    ) { viagem ->

                        ViagemSwipeItem(
                            viagem = viagem,
                            onDelete = { vm.deletar(viagem) },
                            onLongClick = { onEditar(viagem.id) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun ViagemSwipeItem(
    viagem: ViagemEntity,
    onDelete: () -> Unit,
    onLongClick: () -> Unit
) {

    val dateFormatter = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    }

    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
    }

    val dismissState = rememberSwipeToDismissBoxState(

        confirmValueChange = { value ->

            if (value == SwipeToDismissBoxValue.EndToStart) {

                onDelete()
                true

            } else false
        },

        positionalThreshold = { it * 0.4f }
    )

    SwipeToDismissBox(

        state = dismissState,

        enableDismissFromStartToEnd = false,

        enableDismissFromEndToStart = true,

        backgroundContent = {

            val color by animateColorAsState(

                targetValue = if (
                    dismissState.dismissDirection ==
                    SwipeToDismissBoxValue.EndToStart
                )

                    MaterialTheme.colorScheme.errorContainer

                else Color.Transparent,

                label = "swipe_bg"
            )

            Box(

                modifier = Modifier
                    .fillMaxSize()

                    .padding(
                        horizontal = 16.dp,
                        vertical = 6.dp
                    )

                    .clip(RoundedCornerShape(22.dp))

                    .background(color),

                contentAlignment = Alignment.CenterEnd

            ) {

                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Excluir",

                    tint = MaterialTheme.colorScheme.onErrorContainer,

                    modifier = Modifier.padding(end = 20.dp)
                )
            }
        },

        content = {

            Card(

                modifier = Modifier
                    .fillMaxWidth()

                    .padding(
                        horizontal = 16.dp,
                        vertical = 6.dp
                    )

                    .combinedClickable(
                        onClick = {},
                        onLongClick = onLongClick
                    ),

                shape = RoundedCornerShape(22.dp),

                elevation = CardDefaults.cardElevation(
                    defaultElevation = 8.dp
                ),

                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF2F2F2)
                )
            ) {

                Row(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),

                    verticalAlignment = Alignment.CenterVertically,

                    horizontalArrangement = Arrangement.spacedBy(14.dp)

                ) {

                    val isLazer = viagem.tipo == "LAZER"

                    Box(

                        modifier = Modifier
                            .size(58.dp)

                            .clip(CircleShape)

                            .background(
                                if (isLazer)
                                    Color(0xFF80DEEA)
                                else
                                    Color(0xFF90CAF9)
                            ),

                        contentAlignment = Alignment.Center
                    ) {

                        Icon(

                            imageVector =
                                if (isLazer)
                                    Icons.Default.BeachAccess
                                else
                                    Icons.Default.Work,

                            contentDescription =
                                if (isLazer)
                                    "Lazer"
                                else
                                    "Negócios",

                            tint =
                                if (isLazer)
                                    Color(0xFF00838F)
                                else
                                    Color(0xFF1565C0),

                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = viagem.destino,

                            style = MaterialTheme.typography.titleMedium,

                            fontWeight = FontWeight.Bold,

                            maxLines = 1
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(

                            text =
                                "${dateFormatter.format(Date(viagem.dataInicio))} → " +
                                        dateFormatter.format(Date(viagem.dataFim)),

                            style = MaterialTheme.typography.bodySmall,

                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(

                            text = currencyFormatter.format(viagem.orcamento),

                            style = MaterialTheme.typography.bodyMedium,

                            color = Color(0xFF3F51B5),

                            fontWeight = FontWeight.Bold
                        )
                    }

                    SuggestionChip(

                        onClick = {},

                        shape = RoundedCornerShape(12.dp),

                        label = {

                            Text(
                                if (isLazer)
                                    "Lazer"
                                else
                                    "Negócios",

                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    )
                }
            }
        }
    )
}