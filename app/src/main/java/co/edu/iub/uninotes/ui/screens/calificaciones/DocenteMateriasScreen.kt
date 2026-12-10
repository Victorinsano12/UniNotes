package co.edu.iub.uninotes.ui.screens.calificaciones

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.ui.components.ContenidoCarga
import co.edu.iub.uninotes.ui.components.TarjetaMateria
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.calificaciones.DocenteMateriasUiState
import co.edu.iub.uninotes.ui.viewModel.calificaciones.DocenteMateriasViewModel

@Composable
fun DocenteMateriasRoute(
    onBack: () -> Unit,
    onMateria: (Int) -> Unit,
    viewModel: DocenteMateriasViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.cargar() }
    DocenteMateriasScreen(uiState, onBack, onMateria, onReintentar = viewModel::cargar)
}

@Composable
fun DocenteMateriasScreen(
    uiState: DocenteMateriasUiState,
    onBack: () -> Unit,
    onMateria: (Int) -> Unit,
    onReintentar: () -> Unit
) {
    Scaffold(
        topBar = { UniTopBar(titulo = "Cargar notas", subtitulo = "Módulos que dictas", onBack = onBack) }
    ) { padding ->
        ContenidoCarga(
            cargando = uiState.cargando,
            error = uiState.error,
            estaVacio = uiState.materias.isEmpty(),
            onReintentar = onReintentar,
            tituloVacio = "No tienes módulos asignados",
            mensajeVacio = "El administrador debe asignarte como docente de un módulo.",
            modifier = Modifier.padding(padding)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.materias, key = { it.id }) { materia ->
                    TarjetaMateria(
                        materia = materia,
                        onClick = { onMateria(materia.id) },
                        accion = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) }
                    )
                }
            }
        }
    }
}
