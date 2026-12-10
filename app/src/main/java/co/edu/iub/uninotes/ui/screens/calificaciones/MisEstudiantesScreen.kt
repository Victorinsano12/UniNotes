package co.edu.iub.uninotes.ui.screens.calificaciones

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.ui.components.ContenidoCarga
import co.edu.iub.uninotes.ui.components.Etiqueta
import co.edu.iub.uninotes.ui.components.NotaCirculo
import co.edu.iub.uninotes.ui.components.TarjetaPersona
import co.edu.iub.uninotes.ui.theme.Peligro
import co.edu.iub.uninotes.ui.theme.PeligroSuave
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.calificaciones.FilaEstudiante
import co.edu.iub.uninotes.ui.state.calificaciones.MisEstudiantesUiState
import co.edu.iub.uninotes.ui.util.formatoPorcentaje
import co.edu.iub.uninotes.ui.viewModel.calificaciones.MisEstudiantesViewModel

@Composable
fun MisEstudiantesRoute(
    onBack: () -> Unit,
    onPlanilla: (Int) -> Unit,
    viewModel: MisEstudiantesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.cargar() }
    MisEstudiantesScreen(
        uiState = uiState,
        onBack = onBack,
        onPlanilla = onPlanilla,
        onModulo = viewModel::onModulo,
        onBusqueda = viewModel::onBusqueda,
        onSoloEnRiesgo = viewModel::onSoloEnRiesgo,
        onReintentar = viewModel::cargar
    )
}

@Composable
fun MisEstudiantesScreen(
    uiState: MisEstudiantesUiState,
    onBack: () -> Unit,
    onPlanilla: (Int) -> Unit,
    onModulo: (Int?) -> Unit,
    onBusqueda: (String) -> Unit,
    onSoloEnRiesgo: (Boolean) -> Unit,
    onReintentar: () -> Unit
) {
    Scaffold(
        topBar = {
            UniTopBar(
                titulo = "Mis estudiantes",
                subtitulo = "${uiState.totalEnRiesgo} en riesgo de perder",
                onBack = onBack
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = uiState.busqueda,
                onValueChange = onBusqueda,
                placeholder = { Text("Buscar por nombre o cédula") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.soloEnRiesgo,
                        onClick = { onSoloEnRiesgo(!uiState.soloEnRiesgo) },
                        label = { Text("En riesgo") },
                        leadingIcon = { Icon(Icons.Outlined.Warning, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
                item {
                    FilterChip(selected = uiState.moduloId == null, onClick = { onModulo(null) }, label = { Text("Todos") })
                }
                items(uiState.modulos, key = { it.materia.id }) { modulo ->
                    FilterChip(
                        selected = uiState.moduloId == modulo.materia.id,
                        onClick = { onModulo(modulo.materia.id) },
                        label = { Text(modulo.materia.codigo) }
                    )
                }
            }
            ContenidoCarga(
                cargando = uiState.cargando,
                error = uiState.error,
                estaVacio = uiState.filas.isEmpty(),
                onReintentar = onReintentar,
                tituloVacio = "Sin estudiantes",
                mensajeVacio = "No hay estudiantes con este filtro."
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.filas, key = { "${it.materia.id}-${it.estudiante.estudianteId}" }) { fila ->
                        TarjetaEstudianteDocente(fila, onClick = { onPlanilla(fila.materia.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaEstudianteDocente(fila: FilaEstudiante, onClick: () -> Unit) {
    val e = fila.estudiante
    val evaluado = e.porcentajeEvaluado > 0
    TarjetaPersona(
        nombre = e.nombre,
        detalle = "${fila.materia.codigo} · ${fila.materia.nombre}",
        secundario = if (evaluado) "Evaluado ${e.porcentajeEvaluado.formatoPorcentaje()}" else "Sin notas todavía",
        onClick = onClick,
        etiquetas = { if (fila.enRiesgo) Etiqueta("En riesgo", Peligro, PeligroSuave) },
        final = { NotaCirculo(if (evaluado) e.definitiva else null, fila.materia.notaMinima, tamano = 40.dp) }
    )
}
