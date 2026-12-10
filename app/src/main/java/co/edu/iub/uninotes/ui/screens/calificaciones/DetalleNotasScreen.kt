package co.edu.iub.uninotes.ui.screens.calificaciones

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import co.edu.iub.uninotes.domain.model.NotaEvaluacion
import co.edu.iub.uninotes.ui.components.ContenidoCarga
import co.edu.iub.uninotes.ui.components.EtiquetaEstadoMateria
import co.edu.iub.uninotes.ui.components.NotaCirculo
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.calificaciones.DetalleNotasUiState
import co.edu.iub.uninotes.ui.util.formatoFecha
import co.edu.iub.uninotes.ui.util.formatoNota
import co.edu.iub.uninotes.ui.util.formatoPorcentaje
import co.edu.iub.uninotes.ui.viewModel.calificaciones.DetalleNotasViewModel

@Composable
fun DetalleNotasRoute(
    onBack: () -> Unit,
    onProyeccion: (Int) -> Unit,
    viewModel: DetalleNotasViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.cargar() }
    DetalleNotasScreen(
        uiState = uiState,
        onBack = onBack,
        onProyeccion = { onProyeccion(viewModel.materiaId) },
        onReintentar = viewModel::cargar
    )
}

@Composable
fun DetalleNotasScreen(
    uiState: DetalleNotasUiState,
    onBack: () -> Unit,
    onProyeccion: () -> Unit,
    onReintentar: () -> Unit
) {
    val detalle = uiState.detalle
    Scaffold(
        topBar = {
            UniTopBar(
                titulo = detalle?.resumen?.materia?.nombre ?: "Notas",
                subtitulo = detalle?.resumen?.materia?.codigo,
                onBack = onBack
            )
        }
    ) { padding ->
        ContenidoCarga(
            cargando = uiState.cargando,
            error = uiState.error,
            estaVacio = detalle == null,
            onReintentar = onReintentar,
            tituloVacio = "",
            mensajeVacio = "",
            modifier = Modifier.padding(padding)
        ) {
            val resumen = detalle!!.resumen
            val notaMinima = resumen.materia.notaMinima
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                NotaCirculo(resumen.acumulado, notaMinima, tamano = 64.dp)
                                Column(Modifier.weight(1f)) {
                                    Text("Nota acumulada", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Evaluado ${resumen.porcentajeEvaluado.formatoPorcentaje()} · aprueba con ${notaMinima.formatoNota()}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                EtiquetaEstadoMateria(resumen.estado)
                            }
                            FilledTonalButton(onClick = onProyeccion, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.AutoMirrored.Outlined.TrendingUp, contentDescription = null)
                                Text("¿Cuánto necesito sacar?", modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                    }
                }
                item {
                    Text("Notas por corte (30 % · 30 % · 40 %)", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
                }
                if (detalle.evaluaciones.isEmpty()) {
                    item { Text("El docente todavía no ha registrado notas.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                items(detalle.evaluaciones, key = { it.evaluacionId }) { nota ->
                    FilaEvaluacion(nota, notaMinima)
                }
            }
        }
    }
}

@Composable
private fun FilaEvaluacion(nota: NotaEvaluacion, notaMinima: Double) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NotaCirculo(nota.valor, notaMinima, tamano = 44.dp)
            Column(Modifier.weight(1f)) {
                Text(nota.nombre, style = MaterialTheme.typography.titleSmall)
                Text(
                    listOfNotNull("Vale ${nota.porcentaje.formatoPorcentaje()}", nota.fecha?.formatoFecha()).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Aporte", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(nota.aporte?.formatoNota() ?: "Pendiente", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
