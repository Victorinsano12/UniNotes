package co.edu.iub.uninotes.ui.screens.apuntes

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.domain.model.Foto
import co.edu.iub.uninotes.ui.components.ConfirmarDialog
import co.edu.iub.uninotes.ui.components.ContenidoCarga
import co.edu.iub.uninotes.ui.components.ObservarEventos
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.apuntes.ApunteDetalleUiState
import co.edu.iub.uninotes.ui.state.apuntes.MAX_FOTOS
import co.edu.iub.uninotes.ui.util.aColor
import co.edu.iub.uninotes.ui.util.formatoFechaHora
import co.edu.iub.uninotes.ui.viewModel.apuntes.ApunteDetalleViewModel
import coil3.compose.AsyncImage
import java.io.File

@Composable
fun ApunteDetalleRoute(
    onBack: () -> Unit,
    onEditar: (Int) -> Unit,
    onFoto: (apunteId: Int, indice: Int) -> Unit,
    viewModel: ApunteDetalleViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    ObservarEventos(viewModel.eventos, snackbar, onGuardado = onBack)
    LaunchedEffect(Unit) { viewModel.cargar() }

    val context = LocalContext.current
    var uriCamara by rememberSaveable { mutableStateOf<String?>(null) }
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = uriCamara
        if (ok && uri != null) viewModel.subirFoto(uri)
    }
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.subirFoto(uri.toString())
    }

    ApunteDetalleScreen(
        uiState = uiState,
        snackbar = snackbar,
        onBack = onBack,
        onEditar = { onEditar(viewModel.apunteId) },
        onEliminar = viewModel::eliminar,
        onCamara = {
            val uri = crearUriFoto(context)
            uriCamara = uri.toString()
            camara.launch(uri)
        },
        onGaleria = { galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        onFoto = { indice -> onFoto(viewModel.apunteId, indice) },
        onQuitarFoto = viewModel::quitarFoto,
        onReintentar = viewModel::cargar
    )
}

private fun crearUriFoto(context: Context): Uri {
    val carpeta = File(context.cacheDir, "fotos").apply { mkdirs() }
    val archivo = File(carpeta, "foto_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
}

@Composable
fun ApunteDetalleScreen(
    uiState: ApunteDetalleUiState,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    onCamara: () -> Unit,
    onGaleria: () -> Unit,
    onFoto: (Int) -> Unit,
    onQuitarFoto: (Foto) -> Unit,
    onReintentar: () -> Unit
) {
    var confirmarEliminar by remember { mutableStateOf(false) }
    var fotoPorQuitar by remember { mutableStateOf<Foto?>(null) }
    val apunte = uiState.apunte

    Scaffold(
        topBar = {
            UniTopBar(
                titulo = apunte?.titulo ?: "Apunte",
                subtitulo = apunte?.materiaNombre,
                onBack = onBack,
                acciones = {
                    if (apunte != null) {
                        IconButton(onClick = onEditar) { Icon(Icons.Outlined.Edit, contentDescription = "Editar") }
                        IconButton(onClick = { confirmarEliminar = true }) { Icon(Icons.Outlined.Delete, contentDescription = "Eliminar") }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        ContenidoCarga(
            cargando = uiState.cargando,
            error = uiState.error,
            estaVacio = apunte == null,
            onReintentar = onReintentar,
            tituloVacio = "",
            mensajeVacio = "",
            modifier = Modifier.padding(padding)
        ) {
            apunte!!
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Actualizado: ${apunte.actualizadoEn.formatoFechaHora()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = apunte.color.aColor()
                )
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        apunte.contenido.ifBlank { "Sin contenido. Toca el lápiz para escribir." },
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (apunte.contenido.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Fotos", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Text("${apunte.fotos.size} de $MAX_FOTOS", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (uiState.subiendoFoto) LinearProgressIndicator(Modifier.fillMaxWidth())

                apunte.fotos.withIndex().chunked(3).forEach { fila ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        fila.forEach { (indice, foto) ->
                            Box(Modifier.weight(1f).aspectRatio(1f)) {
                                AsyncImage(
                                    model = foto.url,
                                    contentDescription = "Foto ${indice + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { onFoto(indice) }
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.45f))
                                        .clickable { fotoPorQuitar = foto },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Quitar foto", tint = Color.White, modifier = Modifier.size(13.dp))
                                }
                            }
                        }
                        repeat(3 - fila.size) { Box(Modifier.weight(1f)) }
                    }
                }

                if (uiState.puedeAgregarFotos) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = onCamara, enabled = !uiState.subiendoFoto, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.PhotoCamera, contentDescription = null)
                            Text("Cámara", modifier = Modifier.padding(start = 8.dp))
                        }
                        OutlinedButton(onClick = onGaleria, enabled = !uiState.subiendoFoto, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.PhotoLibrary, contentDescription = null)
                            Text("Galería", modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                } else {
                    Text(
                        "Llegaste al máximo de $MAX_FOTOS fotos. Quita una para agregar otra.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (confirmarEliminar) {
        ConfirmarDialog(
            titulo = "Eliminar apunte",
            mensaje = "Se eliminará el apunte con todas sus fotos.",
            onConfirmar = { confirmarEliminar = false; onEliminar() },
            onCancelar = { confirmarEliminar = false }
        )
    }
    fotoPorQuitar?.let { foto ->
        ConfirmarDialog(
            titulo = "Quitar foto",
            mensaje = "¿Quitar esta foto del apunte?",
            textoConfirmar = "Quitar",
            onConfirmar = { onQuitarFoto(foto); fotoPorQuitar = null },
            onCancelar = { fotoPorQuitar = null }
        )
    }
}
