package co.edu.iub.uninotes.ui.screens.actividades

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.domain.model.Actividad
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.ui.components.ConfirmarDialog
import co.edu.iub.uninotes.ui.components.ContenidoCarga
import co.edu.iub.uninotes.ui.components.ObservarEventos
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.actividades.ActividadesDocenteUiState
import co.edu.iub.uninotes.ui.viewModel.actividades.ActividadesDocenteViewModel

@Composable
fun ActividadesDocenteRoute(
    onBack: () -> Unit,
    onNueva: () -> Unit,
    onEditar: (Int) -> Unit,
    viewModel: ActividadesDocenteViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    ObservarEventos(viewModel.eventos, snackbar)
    LaunchedEffect(Unit) { viewModel.cargar() }

    ActividadesDocenteScreen(
        uiState = uiState,
        snackbar = snackbar,
        onBack = onBack,
        onNueva = onNueva,
        onEditar = onEditar,
        onFiltroMateria = viewModel::onFiltroMateria,
        onEliminar = viewModel::eliminar,
        onReintentar = viewModel::cargar
    )
}

@Composable
fun ActividadesDocenteScreen(
    uiState: ActividadesDocenteUiState,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onNueva: () -> Unit,
    onEditar: (Int) -> Unit,
    onFiltroMateria: (Materia?) -> Unit,
    onEliminar: (Actividad) -> Unit,
    onReintentar: () -> Unit
) {
    var porEliminar by remember { mutableStateOf<Actividad?>(null) }

    Scaffold(
        topBar = { UniTopBar(titulo = "Actividades", subtitulo = "Publicadas para tus estudiantes", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNueva,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Publicar") }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (uiState.materias.size > 1) {
                Row(
                    Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(selected = uiState.filtroMateria == null, onClick = { onFiltroMateria(null) }, label = { Text("Todas") })
                    uiState.materias.forEach { m ->
                        FilterChip(selected = uiState.filtroMateria?.id == m.id, onClick = { onFiltroMateria(m) }, label = { Text(m.codigo) })
                    }
                }
            }
            ContenidoCarga(
                cargando = uiState.cargando,
                error = uiState.error,
                estaVacio = uiState.actividades.isEmpty(),
                onReintentar = onReintentar,
                tituloVacio = "Sin actividades",
                mensajeVacio = "Publica tareas, entregas o exámenes para que tus estudiantes los vean."
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.actividades, key = { it.id }) { actividad ->
                        TarjetaActividad(
                            actividad = actividad,
                            onClick = { onEditar(actividad.id) },
                            pie = { AvanceEstudiantes(actividad, onEliminar = { porEliminar = actividad }) }
                        )
                    }
                }
            }
        }
    }

    porEliminar?.let { actividad ->
        ConfirmarDialog(
            titulo = "Eliminar actividad",
            mensaje = "¿Eliminar \"${actividad.titulo}\"? Los estudiantes dejarán de verla.",
            onConfirmar = { onEliminar(actividad); porEliminar = null },
            onCancelar = { porEliminar = null }
        )
    }
}

@Composable
private fun AvanceEstudiantes(actividad: Actividad, onEliminar: () -> Unit) {
    val total = actividad.totalEstudiantes ?: 0
    val hechas = actividad.completadas ?: 0
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "$hechas de $total estudiantes la completaron",
                style = MaterialTheme.typography.labelMedium
            )
            LinearProgressIndicator(
                progress = { if (total == 0) 0f else hechas.toFloat() / total },
                modifier = Modifier.fillMaxWidth()
            )
        }
        IconButton(onClick = onEliminar) {
            Icon(Icons.Outlined.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
        }
    }
}
