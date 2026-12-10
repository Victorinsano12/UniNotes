package co.edu.iub.uninotes.ui.screens.calificaciones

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
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import co.edu.iub.uninotes.ui.components.ObservarEventos
import co.edu.iub.uninotes.ui.util.compartirBoletinPdf
import androidx.compose.material3.LinearProgressIndicator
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
import co.edu.iub.uninotes.domain.model.ResumenMateria
import co.edu.iub.uninotes.ui.components.ContenidoCarga
import co.edu.iub.uninotes.ui.components.EtiquetaEstadoMateria
import co.edu.iub.uninotes.ui.components.NotaCirculo
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.calificaciones.MisNotasUiState
import co.edu.iub.uninotes.ui.theme.AmarilloIub
import co.edu.iub.uninotes.ui.theme.AzulIub
import co.edu.iub.uninotes.ui.util.aColor
import co.edu.iub.uninotes.ui.util.formatoNota
import co.edu.iub.uninotes.ui.util.formatoPorcentaje
import co.edu.iub.uninotes.ui.viewModel.calificaciones.MisNotasViewModel

@Composable
fun MisNotasRoute(
    onBack: () -> Unit,
    onMateria: (Int) -> Unit,
    viewModel: MisNotasViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    ObservarEventos(viewModel.eventos, snackbar)
    LaunchedEffect(Unit) { viewModel.cargar() }

    LaunchedEffect(uiState.boletin) {
        uiState.boletin?.let { boletin ->
            compartirBoletinPdf(context, boletin)
            viewModel.boletinCompartido()
        }
    }

    MisNotasScreen(uiState, snackbar, onBack, onMateria, onReintentar = viewModel::cargar, onBoletin = viewModel::prepararBoletin)
}

@Composable
fun MisNotasScreen(
    uiState: MisNotasUiState,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onMateria: (Int) -> Unit,
    onReintentar: () -> Unit,
    onBoletin: () -> Unit
) {
    val resumen = uiState.resumen
    Scaffold(
        topBar = { UniTopBar(titulo = "Mis notas", subtitulo = "Semestre en curso", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            if (!resumen?.materias.isNullOrEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { if (!uiState.generandoBoletin) onBoletin() },
                    icon = {
                        if (uiState.generandoBoletin) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        else Icon(Icons.Outlined.PictureAsPdf, contentDescription = null)
                    },
                    text = { Text(if (uiState.generandoBoletin) "Generando..." else "Boletín PDF") }
                )
            }
        }
    ) { padding ->
        ContenidoCarga(
            cargando = uiState.cargando,
            error = uiState.error,
            estaVacio = resumen == null || resumen.materias.isEmpty(),
            onReintentar = onReintentar,
            tituloVacio = "Sin módulos",
            mensajeVacio = "Aún no tienes módulos matriculados.",
            modifier = Modifier.padding(padding)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = AzulIub), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(resumen!!.promedio.formatoNota(), style = MaterialTheme.typography.displaySmall, color = AmarilloIub)
                            Column {
                                Text("Promedio ponderado", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary)
                                Text(
                                    "${resumen.materias.size} módulos · ${resumen.creditos} créditos",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
                items(resumen!!.materias, key = { it.materia.id }) { item ->
                    TarjetaResumenMateria(item, onClick = { onMateria(item.materia.id) })
                }
            }
        }
    }
}

@Composable
private fun TarjetaResumenMateria(item: ResumenMateria, onClick: () -> Unit) {
    val materia = item.materia
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(6.dp).fillMaxHeight().background(materia.color.aColor()))
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                NotaCirculo(item.acumulado, materia.notaMinima)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(materia.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Evaluado ${item.porcentajeEvaluado.formatoPorcentaje()} · ${materia.creditos} créditos",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(
                        progress = { (item.porcentajeEvaluado / 100).toFloat() },
                        color = materia.color.aColor(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                EtiquetaEstadoMateria(item.estado)
            }
        }
    }
}
