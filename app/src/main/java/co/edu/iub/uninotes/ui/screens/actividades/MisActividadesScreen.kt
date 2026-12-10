package co.edu.iub.uninotes.ui.screens.actividades

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.domain.model.Actividad
import co.edu.iub.uninotes.domain.model.EstadoActividad
import co.edu.iub.uninotes.ui.components.ContenidoCarga
import co.edu.iub.uninotes.ui.components.EtiquetaEstadoActividad
import co.edu.iub.uninotes.ui.components.ObservarEventos
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.actividades.MisActividadesUiState
import co.edu.iub.uninotes.ui.viewModel.actividades.MisActividadesViewModel

@Composable
fun MisActividadesRoute(
    onBack: () -> Unit,
    viewModel: MisActividadesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    ObservarEventos(viewModel.eventos, snackbar)
    LaunchedEffect(Unit) { viewModel.cargar() }

    MisActividadesScreen(
        uiState = uiState,
        snackbar = snackbar,
        onBack = onBack,
        onFiltroEstado = viewModel::onFiltroEstado,
        onAlternar = viewModel::alternar,
        onReintentar = viewModel::cargar
    )
}

@Composable
fun MisActividadesScreen(
    uiState: MisActividadesUiState,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onFiltroEstado: (EstadoActividad?) -> Unit,
    onAlternar: (Actividad) -> Unit,
    onReintentar: () -> Unit
) {
    Scaffold(
        topBar = { UniTopBar(titulo = "Mis actividades", subtitulo = "Tareas, entregas y exámenes", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EstadoActividad.entries.forEach { estado ->
                    FilterChip(
                        selected = uiState.filtroEstado == estado,
                        onClick = { onFiltroEstado(estado) },
                        label = { Text("${estado.etiqueta}s") }
                    )
                }
                FilterChip(selected = uiState.filtroEstado == null, onClick = { onFiltroEstado(null) }, label = { Text("Todas") })
            }
            ContenidoCarga(
                cargando = uiState.cargando,
                error = uiState.error,
                estaVacio = uiState.actividades.isEmpty(),
                onReintentar = onReintentar,
                tituloVacio = when (uiState.filtroEstado) {
                    EstadoActividad.PENDIENTE -> "¡Estás al día!"
                    else -> "Sin actividades"
                },
                mensajeVacio = "No hay actividades en esta lista."
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.actividades, key = { it.id }) { actividad ->
                        val estado = actividad.estado ?: EstadoActividad.PENDIENTE
                        TarjetaActividad(
                            actividad = actividad,
                            inicio = {
                                Checkbox(
                                    checked = estado == EstadoActividad.COMPLETADA,
                                    onCheckedChange = { onAlternar(actividad) },
                                    enabled = estado != EstadoActividad.VENCIDA
                                )
                            },
                            pie = { EtiquetaEstadoActividad(estado) }
                        )
                    }
                }
            }
        }
    }
}
