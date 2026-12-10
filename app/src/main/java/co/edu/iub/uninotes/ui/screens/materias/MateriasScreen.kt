package co.edu.iub.uninotes.ui.screens.materias

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.ui.components.ContenidoCarga
import co.edu.iub.uninotes.ui.components.FiltroProgramas
import co.edu.iub.uninotes.ui.components.TarjetaMateria
import co.edu.iub.uninotes.ui.components.Etiqueta
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.materias.MateriasUiState
import co.edu.iub.uninotes.ui.util.aColor
import co.edu.iub.uninotes.ui.viewModel.materias.MateriasViewModel

@Composable
fun MateriasRoute(
    onBack: () -> Unit,
    onNueva: () -> Unit,
    onEditar: (Int) -> Unit,
    viewModel: MateriasViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.cargar() }

    MateriasScreen(
        uiState = uiState,
        onBack = onBack,
        onNueva = onNueva,
        onEditar = onEditar,
        onBusqueda = viewModel::onBusqueda,
        onPrograma = viewModel::onPrograma,
        onReintentar = viewModel::cargar
    )
}

@Composable
fun MateriasScreen(
    uiState: MateriasUiState,
    onBack: () -> Unit,
    onNueva: () -> Unit,
    onEditar: (Int) -> Unit,
    onBusqueda: (String) -> Unit,
    onPrograma: (String?) -> Unit,
    onReintentar: () -> Unit
) {
    Scaffold(
        topBar = { UniTopBar(titulo = "Módulos", subtitulo = "Catálogo por carrera", onBack = onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNueva,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Nuevo módulo") }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = uiState.busqueda,
                onValueChange = onBusqueda,
                placeholder = { Text("Buscar por nombre o código") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )
            FiltroProgramas(uiState.programas, uiState.programa, onPrograma, Modifier.padding(bottom = 12.dp))
            ContenidoCarga(
                cargando = uiState.cargando,
                error = uiState.error,
                estaVacio = uiState.materiasFiltradas.isEmpty(),
                onReintentar = onReintentar,
                tituloVacio = "No hay módulos",
                mensajeVacio = "Crea el primer módulo del catálogo."
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.materiasFiltradas, key = { it.id }) { materia ->
                        TarjetaMateria(materia, onClick = { onEditar(materia.id) })
                    }
                }
            }
        }
    }
}
