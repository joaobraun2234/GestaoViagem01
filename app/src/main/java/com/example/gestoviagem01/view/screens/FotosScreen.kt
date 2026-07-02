package com.example.gestoviagem01.view.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.gestoviagem01.MyApp
import com.example.gestoviagem01.data.local.entity.FotoEntity
import com.example.gestoviagem01.viewmodel.FotosViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FotosScreen(
    viagemId: Long,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as MyApp
    val viewModel: FotosViewModel = viewModel(
        factory = FotosViewModel.Factory(app.fotosRepository, viagemId)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showPickerDialog by remember { mutableStateOf(false) }
    var cameraImageUri by remember { mutableStateOf<Uri?>(null) }

    // Gallery picker using PickVisualMedia intent
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            val savedUri = copyToAppStorage(context, it, viagemId)
            viewModel.adicionarFoto(savedUri)
        }
    }

    // Camera capture using TakePicture intent
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraImageUri?.let { viewModel.adicionarFoto(it.toString()) }
        }
    }

    val gradient = Brush.verticalGradient(
        listOf(
            Color(0xFF6EC6CA),
            Color(0xFF9FA8DA),
            Color(0xFFF48FB1),
            Color(0xFFFFCC80)
        )
    )

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = { Text("📷 Fotos da Viagem") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showPickerDialog = true }) {
                Icon(Icons.Default.AddAPhoto, contentDescription = "Adicionar foto")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(innerPadding)
        ) {
            if (uiState.fotos.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(72.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Nenhuma foto adicionada",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Toque no botão + para adicionar",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(uiState.fotos, key = { it.id }) { foto ->
                        FotoItem(
                            foto = foto,
                            onDelete = { viewModel.deletarFoto(foto) }
                        )
                    }
                }
            }
        }
    }

    // Dialog to choose between gallery and camera
    if (showPickerDialog) {
        AlertDialog(
            onDismissRequest = { showPickerDialog = false },
            title = { Text("Adicionar Foto") },
            text = { Text("Escolha a origem da foto:") },
            confirmButton = {
                TextButton(onClick = {
                    showPickerDialog = false
                    galleryLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Galeria")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPickerDialog = false
                    val uri = createCameraUri(context, viagemId)
                    cameraImageUri = uri
                    cameraLauncher.launch(uri)
                }) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Câmera")
                }
            }
        )
    }
}

@Composable
private fun FotoItem(foto: FotoEntity, onDelete: () -> Unit) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.aspectRatio(1f)) {
        AsyncImage(
            model = foto.uri,
            contentDescription = "Foto da viagem",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Delete button overlay
        IconButton(
            onClick = { showDeleteDialog = true },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(32.dp)
                .background(Color.Black.copy(alpha = 0.45f))
        ) {
            Icon(
                Icons.Default.Delete,
                contentDescription = "Excluir foto",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Excluir foto?") },
            text = { Text("Esta ação não pode ser desfeita.") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete()
                    showDeleteDialog = false
                }) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

/** Creates a FileProvider content URI for a new camera photo file. */
private fun createCameraUri(context: Context, viagemId: Long): Uri {
    val dir = File(context.filesDir, "fotos_viagem/$viagemId")
    dir.mkdirs()
    val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
}

/** Copies a gallery URI to app-private storage and returns a FileProvider content URI string. */
private fun copyToAppStorage(context: Context, sourceUri: Uri, viagemId: Long): String {
    val dir = File(context.filesDir, "fotos_viagem/$viagemId")
    dir.mkdirs()
    val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
    context.contentResolver.openInputStream(sourceUri)?.use { input ->
        file.outputStream().use { output ->
            input.copyTo(output)
        }
    }
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    ).toString()
}

