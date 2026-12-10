package co.edu.iub.uninotes.ui.screens.horario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import co.edu.iub.uninotes.domain.model.DIAS_SEMANA
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.ui.components.BotonPrincipal
import co.edu.iub.uninotes.ui.components.CampoSeleccion
import co.edu.iub.uninotes.ui.components.CampoTexto
import co.edu.iub.uninotes.ui.components.CargandoBox
import co.edu.iub.uninotes.ui.components.ConfirmarDialog
import co.edu.iub.uninotes.ui.components.Desplegable
import co.edu.iub.uninotes.ui.components.ObservarEventos
import co.edu.iub.uninotes.ui.components.SelectorHoraDialog
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.horario.HorarioFormUiState
import co.edu.iub.uninotes.ui.viewModel.horario.HorarioFormViewModel

@Composable
fun HorarioFormRoute(
    onBack: () -> Unit,
    viewModel: HorarioFormViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    ObservarEventos(viewModel.eventos, snackbar, onGuardado = onBack)

    HorarioFormScreen(
        uiState = uiState,
        snackbar = snackbar,
        onBack = onBack,
        onMateria = viewModel::onMateria,
        onDia = viewModel::onDia,
        onHoraInicio = viewModel::onHoraInicio,
        onHoraFin = viewModel::onHoraFin,
        onSalon = viewModel::onSalon,
        onGuardar = viewModel::guardar,
        onEliminar = viewModel::eliminar
    )
}

@Composable
fun HorarioFormScreen(
    uiState: HorarioFormUiState,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onMateria: (Materia) -> Unit,
    onDia: (Int) -> Unit,
    onHoraInicio: (String) -> Unit,
    onHoraFin: (String) -> Unit,
    onSalon: (String) -> Unit,
    onGuardar: () -> Unit,
    onEliminar: () -> Unit
) {
    var editandoInicio by remember { mutableStateOf(false) }
    var editandoFin by remember { mutableStateOf(false) }
    var confirmarEliminar by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            UniTopBar(
                titulo = if (uiState.esEdicion) "Editar clase" else "Nueva clase",
                onBack = onBack,
                acciones = {
                    if (uiState.esEdicion) {
                        IconButton(onClick = { confirmarEliminar = true }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Eliminar clase")
                        }
                    }
                }
            )
        },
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
            Desplegable(
                etiqueta = "Módulo",
                opciones = uiState.materias,
                seleccion = uiState.materia,
                texto = { "${it.codigo} · ${it.nombre}" },
                onSeleccion = onMateria,
                error = uiState.errorMateria
            )
            Desplegable(
                etiqueta = "Día",
                opciones = DIAS_SEMANA.keys.toList(),
                seleccion = uiState.dia,
                texto = { DIAS_SEMANA.getValue(it) },
                onSeleccion = onDia
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoSeleccion(
                    etiqueta = "Inicio", valor = uiState.horaInicio, icono = Icons.Outlined.Schedule,
                    onClick = { editandoInicio = true }, modifier = Modifier.weight(1f)
                )
                CampoSeleccion(
                    etiqueta = "Fin", valor = uiState.horaFin, icono = Icons.Outlined.Schedule,
                    onClick = { editandoFin = true }, modifier = Modifier.weight(1f)
                )
            }
            uiState.errorHora?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            CampoTexto(uiState.salon, onSalon, "Salón (ej. A-301)", icono = Icons.Outlined.MeetingRoom, error = uiState.errorSalon)

            Text(
                "El sistema no permite dos clases al mismo tiempo en el mismo salón ni con el mismo docente.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            BotonPrincipal(
                texto = if (uiState.esEdicion) "Guardar cambios" else "Crear clase",
                onClick = onGuardar,
                cargando = uiState.guardando,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }

    if (editandoInicio) {
        SelectorHoraDialog(uiState.horaInicio, onConfirmar = { onHoraInicio(it); editandoInicio = false }, onCancelar = { editandoInicio = false })
    }
    if (editandoFin) {
        SelectorHoraDialog(uiState.horaFin, onConfirmar = { onHoraFin(it); editandoFin = false }, onCancelar = { editandoFin = false })
    }
    if (confirmarEliminar) {
        ConfirmarDialog(
            titulo = "Eliminar clase",
            mensaje = "¿Eliminar esta clase del horario?",
            onConfirmar = { confirmarEliminar = false; onEliminar() },
            onCancelar = { confirmarEliminar = false }
        )
    }
}
