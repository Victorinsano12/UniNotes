package co.edu.iub.uninotes.ui.screens.actividades

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.domain.model.TipoActividad
import co.edu.iub.uninotes.ui.components.BotonPrincipal
import co.edu.iub.uninotes.ui.components.CampoSeleccion
import co.edu.iub.uninotes.ui.components.CampoTexto
import co.edu.iub.uninotes.ui.components.CargandoBox
import co.edu.iub.uninotes.ui.components.Desplegable
import co.edu.iub.uninotes.ui.components.ObservarEventos
import co.edu.iub.uninotes.ui.components.SelectorFechaDialog
import co.edu.iub.uninotes.ui.components.SelectorHoraDialog
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.actividades.ActividadFormUiState
import co.edu.iub.uninotes.ui.util.formatoFecha
import co.edu.iub.uninotes.ui.viewModel.actividades.ActividadFormViewModel
import java.time.LocalDate

@Composable
fun ActividadFormRoute(
    onBack: () -> Unit,
    viewModel: ActividadFormViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    ObservarEventos(viewModel.eventos, snackbar, onGuardado = onBack)

    ActividadFormScreen(
        uiState = uiState,
        snackbar = snackbar,
        onBack = onBack,
        onMateria = viewModel::onMateria,
        onTitulo = viewModel::onTitulo,
        onDescripcion = viewModel::onDescripcion,
        onTipo = viewModel::onTipo,
        onFecha = viewModel::onFecha,
        onHora = viewModel::onHora,
        onGuardar = viewModel::guardar
    )
}

@Composable
fun ActividadFormScreen(
    uiState: ActividadFormUiState,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onMateria: (Materia) -> Unit,
    onTitulo: (String) -> Unit,
    onDescripcion: (String) -> Unit,
    onTipo: (TipoActividad) -> Unit,
    onFecha: (LocalDate) -> Unit,
    onHora: (String) -> Unit,
    onGuardar: () -> Unit
) {
    var eligiendoFecha by remember { mutableStateOf(false) }
    var eligiendoHora by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { UniTopBar(titulo = if (uiState.esEdicion) "Editar actividad" else "Publicar actividad", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        if (uiState.cargando) {
            CargandoBox(Modifier.padding(padding))
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Tipo", style = MaterialTheme.typography.labelLarge)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                TipoActividad.entries.forEachIndexed { i, tipo ->
                    SegmentedButton(
                        selected = uiState.tipo == tipo,
                        onClick = { onTipo(tipo) },
                        shape = SegmentedButtonDefaults.itemShape(i, TipoActividad.entries.size),
                        icon = { Icon(tipo.icono, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    ) { Text(tipo.etiqueta) }
                }
            }
            Desplegable(
                etiqueta = "Módulo",
                opciones = uiState.materias,
                seleccion = uiState.materia,
                texto = { "${it.codigo} · ${it.nombre}" },
                onSeleccion = onMateria,
                error = uiState.errorMateria
            )
            CampoTexto(uiState.titulo, onTitulo, "Título", error = uiState.errorTitulo)
            CampoTexto(uiState.descripcion, onDescripcion, "Descripción (opcional)", unaLinea = false, minLineas = 4)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoSeleccion(
                    etiqueta = "Fecha límite", valor = uiState.fecha.formatoFecha(), icono = Icons.Outlined.Event,
                    onClick = { eligiendoFecha = true }, modifier = Modifier.weight(1.4f)
                )
                CampoSeleccion(
                    etiqueta = "Hora", valor = uiState.hora.toString(), icono = Icons.Outlined.Schedule,
                    onClick = { eligiendoHora = true }, modifier = Modifier.weight(1f)
                )
            }
            uiState.errorFecha?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            BotonPrincipal(
                texto = if (uiState.esEdicion) "Guardar cambios" else "Publicar actividad",
                onClick = onGuardar,
                cargando = uiState.guardando,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }

    if (eligiendoFecha) {
        SelectorFechaDialog(uiState.fecha, onConfirmar = { onFecha(it); eligiendoFecha = false }, onCancelar = { eligiendoFecha = false })
    }
    if (eligiendoHora) {
        SelectorHoraDialog(uiState.hora.toString(), onConfirmar = { onHora(it); eligiendoHora = false }, onCancelar = { eligiendoHora = false })
    }
}
