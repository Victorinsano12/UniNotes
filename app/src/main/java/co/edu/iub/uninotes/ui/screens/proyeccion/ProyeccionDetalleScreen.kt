package co.edu.iub.uninotes.ui.screens.proyeccion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.domain.model.Escenario
import co.edu.iub.uninotes.ui.components.BotonPrincipal
import co.edu.iub.uninotes.ui.components.ContenidoCarga
import co.edu.iub.uninotes.ui.components.EtiquetaEstadoProyeccion
import co.edu.iub.uninotes.ui.components.ObservarEventos
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.proyeccion.ProyeccionDetalleUiState
import co.edu.iub.uninotes.ui.util.formatoNota
import co.edu.iub.uninotes.ui.util.formatoPorcentaje
import co.edu.iub.uninotes.ui.viewModel.proyeccion.ProyeccionDetalleViewModel

@Composable
fun ProyeccionDetalleRoute(
    onBack: () -> Unit,
    viewModel: ProyeccionDetalleViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    ObservarEventos(viewModel.eventos, snackbar)

    ProyeccionDetalleScreen(
        uiState = uiState,
        snackbar = snackbar,
        onBack = onBack,
        onMeta = viewModel::onMeta,
        onGuardar = viewModel::guardar,
        onReintentar = viewModel::cargar
    )
}

@Composable
fun ProyeccionDetalleScreen(
    uiState: ProyeccionDetalleUiState,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onMeta: (Float) -> Unit,
    onGuardar: () -> Unit,
    onReintentar: () -> Unit
) {
    val p = uiState.proyeccion
    Scaffold(
        topBar = { UniTopBar(titulo = p?.materia?.nombre ?: "Proyección", subtitulo = "Simula tu meta", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        ContenidoCarga(
            cargando = uiState.cargando,
            error = uiState.error,
            estaVacio = p == null,
            onReintentar = onReintentar,
            tituloVacio = "",
            mensajeVacio = "",
            modifier = Modifier.padding(padding)
        ) {
            p!!
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Necesitas sacar", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            EtiquetaEstadoProyeccion(p.estado)
                        }
                        Text(
                            p.notaNecesaria?.formatoNota() ?: "—",
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "en el ${p.porcentajeFaltante.formatoPorcentaje()} que falta por evaluar",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (uiState.calculando) LinearProgressIndicator(Modifier.fillMaxWidth())
                        Text(p.mensaje, style = MaterialTheme.typography.bodySmall)
                    }
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    Dato("Acumulado", p.acumulado.formatoNota())
                    Dato("Evaluado", p.porcentajeEvaluado.formatoPorcentaje())
                    Dato("Aprueba con", p.materia.notaMinima.formatoNota())
                }

                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Tu meta", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Text(uiState.meta.toDouble().formatoNota(), style = MaterialTheme.typography.headlineSmall)
                        }
                        Slider(
                            value = uiState.meta,
                            onValueChange = onMeta,
                            valueRange = 0f..5f,
                            steps = 49
                        )
                        BotonPrincipal(
                            texto = if (p.metaGuardada && !uiState.metaCambiada) "Meta guardada" else "Guardar meta",
                            onClick = onGuardar,
                            cargando = uiState.guardando,
                            habilitado = uiState.metaCambiada
                        )
                    }
                }

                if (p.escenarios.isNotEmpty()) {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Escenarios", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Lo que necesitarías para cada nota final.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            p.escenarios.forEachIndexed { i, escenario ->
                                if (i > 0) HorizontalDivider()
                                FilaEscenario(escenario)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaEscenario(e: Escenario) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Para ${e.meta.formatoNota()}", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(
            e.notaNecesaria?.formatoNota() ?: "—",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(end = 12.dp)
        )
        EtiquetaEstadoProyeccion(e.estado)
    }
}
