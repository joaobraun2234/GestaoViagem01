package com.example.gestoviagem01.view.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gestoviagem01.MyApp
import com.example.gestoviagem01.data.local.entity.ViagemEntity
import com.example.gestoviagem01.viewmodel.MenuViewModel
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    onBackToLogin: () -> Unit,
    onNovaViagem: () -> Unit = {},
    onMinhasViagens: () -> Unit = {},
    onSobre: () -> Unit = {},
    onFotos: (Long) -> Unit = {},
    onRoteiro: (Long) -> Unit = {}
) {
    val context = LocalContext.current
    val app = context.applicationContext as MyApp
    val menuViewModel: MenuViewModel = viewModel(
        factory = MenuViewModel.Factory(context, app.viagemRepository, app.gastoRepository)
    )
    val uiState by menuViewModel.uiState.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) menuViewModel.onPermissionGranted() else menuViewModel.onPermissionDenied()
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    val gradient = Brush.verticalGradient(
        listOf(
            Color(0xFF6EC6CA),
            Color(0xFF9FA8DA),
            Color(0xFFF48FB1),
            Color(0xFFFFCC80)
        )
    )

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Menu 🏠",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.AddCircle, contentDescription = null) },
                    label = { Text("Nova Viagem ✈️") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onNovaViagem()
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Luggage, contentDescription = null) },
                    label = { Text("Minhas Viagens 🧳") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onMinhasViagens()
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Info, contentDescription = null) },
                    label = { Text("Sobre ℹ️") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onSobre()
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                if (uiState.viagemAtual != null) {
                    NavigationBar {
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Route, contentDescription = null) },
                            label = { Text("Roteiro") },
                            selected = false,
                            onClick = { onRoteiro(uiState.viagemAtual!!.id) }
                        )
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.PhotoLibrary, contentDescription = null) },
                            label = { Text("Fotos") },
                            selected = false,
                            onClick = { onFotos(uiState.viagemAtual!!.id) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(gradient)
                    .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Olá, viajante ✈️",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Abrir menu")
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        when {
                            uiState.isLoadingLocation -> {
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text("Obtendo localização...")
                                    }
                                }
                            }
                            uiState.viagemAtual != null -> {
                                ViagemAtualCard(
                                    viagem = uiState.viagemAtual!!,
                                    totalGastos = uiState.totalGastos,
                                    latitude = uiState.latitude,
                                    longitude = uiState.longitude
                                )
                            }
                            uiState.city != null -> {
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("📍 Você está em: ${uiState.city}")
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            "Nenhuma viagem encontrada para esta cidade.",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                            !uiState.hasPermission -> {
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("Permissão de localização necessária para detectar sua viagem atual.")
                                    }
                                }
                            }
                            else -> {
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("Minhas Viagens")
                                        Text("Gerencie suas viagens")
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onBackToLogin,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Sair")
                    }
                }
            }
        }
    }
}

@Composable
private fun ViagemAtualCard(
    viagem: ViagemEntity,
    totalGastos: Double,
    latitude: Double?,
    longitude: Double?
) {
    val context = LocalContext.current
    val locale = remember { Locale.getDefault() }
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy", locale) }
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
    val tipoEmoji = if (viagem.tipo == "LAZER") "🏖️ Lazer" else "💼 Negócios"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "📍 Viagem Atual",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("🗺️ Destino: ${viagem.destino}", style = MaterialTheme.typography.bodyMedium)
            Text("📅 Início: ${sdf.format(Date(viagem.dataInicio))}", style = MaterialTheme.typography.bodyMedium)
            Text("📅 Fim: ${sdf.format(Date(viagem.dataFim))}", style = MaterialTheme.typography.bodyMedium)
            Text("✈️ Tipo: $tipoEmoji", style = MaterialTheme.typography.bodyMedium)
            Text("💰 Orçamento: ${currencyFormat.format(viagem.orcamento)}", style = MaterialTheme.typography.bodyMedium)
            Text("🧾 Total de Gastos: ${currencyFormat.format(totalGastos)}", style = MaterialTheme.typography.bodyMedium)

            if (latitude != null && longitude != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        val label = Uri.encode(viagem.destino)
                        val geoUri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($label)")
                        val mapIntent = Intent(Intent.ACTION_VIEW, geoUri)
                        context.startActivity(mapIntent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Map, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ver no Mapa 🗺️")
                }
            }
        }
    }
}
