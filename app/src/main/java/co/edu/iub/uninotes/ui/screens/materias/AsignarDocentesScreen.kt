package co.edu.iub.uninotes.ui.screens.materias

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.PersonAddAlt
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.domain.model.Usuario
import co.edu.iub.uninotes.ui.components.Avatar
import co.edu.iub.uninotes.ui.components.ContenidoCarga
import co.edu.iub.uninotes.ui.components.FiltroProgramas
import co.edu.iub.uninotes.ui.components.ObservarEventos
import co.edu.iub.uninotes.ui.components.TarjetaMateria
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.materias.AsignarDocentesUiState
import co.edu.iub.uninotes.ui.theme.AmarilloIub
import co.edu.iub.uninotes.ui.theme.AzulIub
import co.edu.iub.uninotes.ui.util.iniciales
import co.edu.iub.uninotes.ui.viewModel.materias.AsignarDocentesViewModel

@Composable
fun AsignarDocentesRoute(
    onBack: () -> Unit,
    viewModel: AsignarDocentesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    ObservarEventos(viewModel.eventos, snackbar)
    LaunchedEffect(Unit) { viewModel.cargar() }

    AsignarDocentesScreen(
        uiState = uiState,
        snackbar = snackbar,
        onBack = onBack,
        onPrograma = viewModel::onPrograma,
        onBusqueda = viewModel::onBusqueda,
        onSoloSinDocente = viewModel::onSoloSinDocente,
        onAbrir = viewModel::abrir,
        onCerrar = viewModel::cerrar,
        onAsignar = viewModel::asignar,
        onReintentar = viewModel::cargar
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsignarDocentesScreen(
    uiState: AsignarDocentesUiState,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onPrograma: (String?) -> Unit,
    onBusqueda: (String) -> Unit,
    onSoloSinDocente: (Boolean) -> Unit,
    onAbrir: (Materia) -> Unit,
    onCerrar: () -> Unit,
    onAsignar: (Usuario?) -> Unit,
    onReintentar: () -> Unit
) {
    Scaffold(
        topBar = {
            UniTopBar(
                titulo = "Asignar docentes",
                subtitulo = "${uiState.sinDocente} módulos sin docente",
                onBack = onBack
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = uiState.busqueda,
                onValueChange = onBusqueda,
                placeholder = { Text("Buscar por nombre o código") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp)
            )
            FilterChip(
                selected = uiState.soloSinDocente,
                onClick = { onSoloSinDocente(!uiState.soloSinDocente) },
                label = { Text("Solo sin docente") },
                leadingIcon = if (uiState.soloSinDocente) {
                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                } else null,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp)
            )
            FiltroProgramas(uiState.programas, uiState.programa, onPrograma, Modifier.padding(bottom = 12.dp))
            ContenidoCarga(
                cargando = uiState.cargando,
                error = uiState.error,
                estaVacio = uiState.materiasFiltradas.isEmpty(),
                onReintentar = onReintentar,
                tituloVacio = "Todo asignado",
                mensajeVacio = "No hay módulos sin docente con este filtro."
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.materiasFiltradas, key = { it.id }) { materia ->
                        TarjetaMateria(
                            materia = materia,
                            onClick = { onAbrir(materia) },
                            accion = {
                                Icon(
                                    Icons.Outlined.PersonAddAlt,
                                    contentDescription = "Asignar docente",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    uiState.seleccionada?.let { materia ->
        ModalBottomSheet(onDismissRequest = onCerrar) {
            ElegirDocente(materia, uiState, onAsignar)
        }
    }
}

@Composable
private fun ElegirDocente(materia: Materia, uiState: AsignarDocentesUiState, onAsignar: (Usuario?) -> Unit) {
    Column(Modifier.padding(bottom = 32.dp)) {
        Text(
            "¿Quién dictará ${materia.nombre}?",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Text(
            materia.docenteNombre?.let { "Actualmente: $it" } ?: "Aún no tiene docente",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )
        if (uiState.guardando) LinearProgressIndicator(Modifier.fillMaxWidth())
        LazyColumn {
            items(uiState.docentes, key = { it.id }) { docente ->
                val carga = uiState.cargaDe(docente)
                val actual = docente.id == materia.docenteId
                ListItem(
                    headlineContent = { Text(docente.nombre) },
                    supportingContent = {
                        Text(if (carga == 0) "Sin módulos asignados" else "Dicta $carga módulo${if (carga == 1) "" else "s"}")
                    },
                    leadingContent = { Avatar(docente.nombre) },
                    trailingContent = {
                        if (actual) Icon(Icons.Filled.Check, contentDescription = "Asignado", tint = MaterialTheme.colorScheme.primary)
                    },
                    modifier = Modifier.clickable(enabled = !uiState.guardando && !actual) { onAsignar(docente) }
                )
            }
            if (materia.docenteId != null) {
                item {
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Quitar docente", color = MaterialTheme.colorScheme.error) },
                        leadingContent = { Icon(Icons.Outlined.PersonOff, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                        modifier = Modifier.clickable(enabled = !uiState.guardando) { onAsignar(null) }
                    )
                }
            }
        }
    }
}
