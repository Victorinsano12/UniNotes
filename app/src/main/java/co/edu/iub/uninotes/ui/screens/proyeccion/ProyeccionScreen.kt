package co.edu.iub.uninotes.ui.screens.proyeccion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import co.edu.iub.uninotes.domain.model.Proyeccion
import co.edu.iub.uninotes.ui.components.ContenidoCarga
import co.edu.iub.uninotes.ui.components.EtiquetaEstadoProyeccion
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.proyeccion.ProyeccionesUiState
import co.edu.iub.uninotes.ui.util.aColor
import co.edu.iub.uninotes.ui.util.formatoNota
import co.edu.iub.uninotes.ui.viewModel.proyeccion.ProyeccionesViewModel

@Composable
fun ProyeccionRoute(
    onBack: () -> Unit,
    onMateria: (Int) -> Unit,
    viewModel: ProyeccionesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.cargar() }
    ProyeccionScreen(uiState, onBack, onMateria, onReintentar = viewModel::cargar)
}

@Composable
fun ProyeccionScreen(
    uiState: ProyeccionesUiState,
    onBack: () -> Unit,
    onMateria: (Int) -> Unit,
    onReintentar: () -> Unit
) {
    Scaffold(
        topBar = { UniTopBar(titulo = "Proyección", subtitulo = "¿Cuánto necesito sacar?", onBack = onBack) }
    ) { padding ->
        ContenidoCarga(
            cargando = uiState.cargando,
            error = uiState.error,
            estaVacio = uiState.proyecciones.isEmpty(),
            onReintentar = onReintentar,
            tituloVacio = "Sin módulos",
            mensajeVacio = "Cuando tengas módulos matriculados verás aquí tu proyección.",
            modifier = Modifier.padding(padding)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        "Calculamos la nota que necesitas en el porcentaje que falta para llegar a tu meta. Toca un módulo para cambiarlo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(uiState.proyecciones, key = { it.materia.id }) { p ->
                    TarjetaProyeccion(p, onClick = { onMateria(p.materia.id) })
                }
            }
        }
    }
}

@Composable
private fun TarjetaProyeccion(p: Proyeccion, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(6.dp).fillMaxHeight().background(p.materia.color.aColor()))
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(p.materia.nombre, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    EtiquetaEstadoProyeccion(p.estado)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Dato("Acumulado", p.acumulado.formatoNota())
                    Dato("Meta", p.meta.formatoNota())
                    Dato("Necesitas", p.notaNecesaria?.formatoNota() ?: "—")
                }
                Text(p.mensaje, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
internal fun Dato(titulo: String, valor: String) {
    Column {
        Text(titulo, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, style = MaterialTheme.typography.titleMedium)
    }
}
