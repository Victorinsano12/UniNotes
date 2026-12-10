package co.edu.iub.uninotes.ui.screens.calificaciones

import co.edu.iub.uninotes.ui.util.coincideCon
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.domain.model.PORCENTAJES_CORTES
import co.edu.iub.uninotes.ui.components.BotonPrincipal
import co.edu.iub.uninotes.ui.components.ContenidoCarga
import co.edu.iub.uninotes.ui.components.NotaCirculo
import co.edu.iub.uninotes.ui.components.ObservarEventos
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.calificaciones.CamposCortes
import co.edu.iub.uninotes.ui.state.calificaciones.PlanillaUiState
import co.edu.iub.uninotes.ui.viewModel.calificaciones.PlanillaViewModel

private val NOMBRES_CORTES = listOf("1.er corte", "2.º corte", "3.er corte")

@Composable
fun PlanillaRoute(
    onBack: () -> Unit,
    viewModel: PlanillaViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    ObservarEventos(viewModel.eventos, snackbar)

    PlanillaScreen(
        uiState = uiState,
        snackbar = snackbar,
        onBack = onBack,
        onBusqueda = viewModel::onBusqueda,
        onNota = viewModel::onNota,
        definitiva = viewModel::definitiva,
        onGuardar = viewModel::guardar,
        onReintentar = viewModel::cargar
    )
}

@Composable
fun PlanillaScreen(
    uiState: PlanillaUiState,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onBusqueda: (String) -> Unit,
    onNota: (Int, Int, String) -> Unit,
    definitiva: (CamposCortes) -> Double,
    onGuardar: () -> Unit,
    onReintentar: () -> Unit
) {
    val planilla = uiState.planilla
    val estudiantes = planilla?.estudiantes.orEmpty().filter {
        uiState.busqueda.isBlank() ||
            it.nombre.coincideCon(uiState.busqueda) ||
            it.cedula.contains(uiState.busqueda)
    }
    Scaffold(
        topBar = {
            UniTopBar(
                titulo = planilla?.materia?.nombre ?: "Notas por corte",
                subtitulo = planilla?.let { "${it.estudiantes.size} estudiantes · Cortes 30 % · 30 % · 40 %" },
                onBack = onBack
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (!planilla?.estudiantes.isNullOrEmpty()) {
                Surface(shadowElevation = 8.dp) {
                    BotonPrincipal(
                        texto = "Guardar notas",
                        onClick = onGuardar,
                        cargando = uiState.guardando,
                        modifier = Modifier.navigationBarsPadding().imePadding().padding(16.dp)
                    )
                }
            }
        }
    ) { padding ->
        ContenidoCarga(
            cargando = uiState.cargando,
            error = uiState.error,
            estaVacio = planilla?.estudiantes.isNullOrEmpty(),
            onReintentar = onReintentar,
            tituloVacio = "Sin estudiantes",
            mensajeVacio = "El administrador aún no ha matriculado estudiantes en este módulo.",
            modifier = Modifier.padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                uiState.estadisticas?.let { estadisticas ->
                    item { TarjetaEstadisticas(estadisticas) }
                }
                item {
                    OutlinedTextField(
                        value = uiState.busqueda,
                        onValueChange = onBusqueda,
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        placeholder = { Text("Buscar por nombre o cédula") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "Escribe notas de 0.0 a 5.0. Deja vacío el corte que aún no has calificado.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(estudiantes, key = { it.estudianteId }) { estudiante ->
                    val campos = uiState.campos[estudiante.estudianteId] ?: CamposCortes()
                    val errores = uiState.errores[estudiante.estudianteId].orEmpty()
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(estudiante.nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "C.C. ${estudiante.cedula}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    NotaCirculo(nota = definitiva(campos), tamano = 44.dp)
                                    Text("Definitiva", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                campos.comoLista().forEachIndexed { indice, texto ->
                                    OutlinedTextField(
                                        value = texto,
                                        onValueChange = { onNota(estudiante.estudianteId, indice, it) },
                                        label = {
                                            Text(
                                                "${NOMBRES_CORTES[indice]} ${PORCENTAJES_CORTES[indice].toInt()}%",
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        placeholder = { Text("—", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                                        isError = indice in errores,
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.titleMedium.copy(textAlign = TextAlign.Center),
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal,
                                            imeAction = ImeAction.Next
                                        ),
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.width(1.dp)) }
            }
        }
    }
}
