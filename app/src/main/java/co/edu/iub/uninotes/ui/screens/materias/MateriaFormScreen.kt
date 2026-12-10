package co.edu.iub.uninotes.ui.screens.materias

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.LaunchedEffect
import co.edu.iub.uninotes.ui.state.materias.NOTA_MINIMA_APROBACION
import co.edu.iub.uninotes.ui.util.formatoNota
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Delete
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.domain.model.Usuario
import co.edu.iub.uninotes.ui.components.BotonPrincipal
import co.edu.iub.uninotes.ui.components.CampoTexto
import co.edu.iub.uninotes.ui.components.CargandoBox
import co.edu.iub.uninotes.ui.components.ConfirmarDialog
import co.edu.iub.uninotes.ui.components.Desplegable
import co.edu.iub.uninotes.ui.components.ObservarEventos
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.materias.COLORES_MATERIA
import co.edu.iub.uninotes.ui.state.materias.MateriaFormUiState
import co.edu.iub.uninotes.ui.util.aColor
import co.edu.iub.uninotes.ui.viewModel.materias.MateriaFormViewModel

@Composable
fun MateriaFormRoute(
    onBack: () -> Unit,
    onNuevaClase: (Int) -> Unit,
    onEditarClase: (Int) -> Unit,
    viewModel: MateriaFormViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    ObservarEventos(viewModel.eventos, snackbar, onGuardado = onBack)
    LaunchedEffect(Unit) { viewModel.cargarHorarios() }

    MateriaFormScreen(
        uiState = uiState,
        snackbar = snackbar,
        onBack = onBack,
        onCodigo = viewModel::onCodigo,
        onNombre = viewModel::onNombre,
        onCreditos = viewModel::onCreditos,
        onNuevaClase = { uiState.id?.let(onNuevaClase) },
        onEditarClase = onEditarClase,
        onColor = viewModel::onColor,
        onDocente = viewModel::onDocente,
        onPrograma = viewModel::onPrograma,
        onSemestre = viewModel::onSemestre,
        onGuardar = viewModel::guardar,
        onEliminar = viewModel::eliminar
    )
}

@Composable
fun MateriaFormScreen(
    uiState: MateriaFormUiState,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onCodigo: (String) -> Unit,
    onNombre: (String) -> Unit,
    onCreditos: (String) -> Unit,
    onNuevaClase: () -> Unit,
    onEditarClase: (Int) -> Unit,
    onColor: (String) -> Unit,
    onDocente: (Usuario?) -> Unit,
    onPrograma: (String?) -> Unit,
    onSemestre: (String) -> Unit,
    onGuardar: () -> Unit,
    onEliminar: () -> Unit
) {
    var confirmarEliminar by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            UniTopBar(
                titulo = if (uiState.esEdicion) "Editar módulo" else "Nuevo módulo",
                onBack = onBack,
                acciones = {
                    if (uiState.esEdicion) {
                        IconButton(onClick = { confirmarEliminar = true }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Eliminar módulo")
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
            CampoTexto(uiState.codigo, onCodigo, "Código (ej. MOV501)", error = uiState.errorCodigo)
            CampoTexto(uiState.nombre, onNombre, "Nombre del módulo", error = uiState.errorNombre)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoTexto(
                    uiState.creditos, onCreditos, "Créditos", error = uiState.errorCreditos,
                    tipoTeclado = KeyboardType.Number, modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = NOTA_MINIMA_APROBACION.formatoNota(),
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    label = { Text("Nota para aprobar") },
                    leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1f)
                )
            }
            Desplegable(
                etiqueta = "Docente",
                opciones = uiState.docentes,
                seleccion = uiState.docente,
                texto = { it.nombre },
                onSeleccion = onDocente,
                opcionNula = "Sin docente asignado",
                onNula = { onDocente(null) }
            )
            Desplegable(
                etiqueta = "Carrera",
                opciones = uiState.programas,
                seleccion = uiState.programa,
                texto = { it },
                onSeleccion = { onPrograma(it) },
                opcionNula = "Transversal (todas las carreras)",
                onNula = { onPrograma(null) }
            )
            CampoTexto(
                valor = uiState.semestre,
                onCambio = onSemestre,
                etiqueta = "Semestre (opcional)",
                tipoTeclado = KeyboardType.Number
            )

            Text("Color", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                COLORES_MATERIA.forEach { hex ->
                    val seleccionado = hex.equals(uiState.color, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(hex.aColor(), CircleShape)
                            .border(if (seleccionado) 3.dp else 0.dp, MaterialTheme.colorScheme.secondary, CircleShape)
                            .clickable { onColor(hex) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (seleccionado) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }

            SeccionHorario(uiState, onNuevaClase, onEditarClase)

            BotonPrincipal(
                texto = if (uiState.esEdicion) "Guardar cambios" else "Crear módulo",
                onClick = onGuardar,
                cargando = uiState.guardando,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }

    if (confirmarEliminar) {
        ConfirmarDialog(
            titulo = "Eliminar módulo",
            mensaje = "Se eliminarán también sus horarios y matrículas. No se puede eliminar si ya tiene calificaciones.",
            onConfirmar = { confirmarEliminar = false; onEliminar() },
            onCancelar = { confirmarEliminar = false }
        )
    }
}

@Composable
private fun SeccionHorario(uiState: MateriaFormUiState, onNuevaClase: () -> Unit, onEditarClase: (Int) -> Unit) {
    Text("Horario de clases", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 16.dp))
    if (!uiState.esEdicion) {
        Text(
            "Primero crea el módulo; luego podrás agregar su horario aquí.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }
    if (uiState.horarios.isEmpty()) {
        Text(
            "Este módulo aún no tiene clases programadas.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    uiState.horarios.forEach { clase ->
        Card(
            onClick = { onEditarClase(clase.id) },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(Modifier.weight(1f)) {
                    Text("${clase.diaNombre} · ${clase.horaInicio} – ${clase.horaFin}", style = MaterialTheme.typography.titleSmall)
                    Text("Salón ${clase.salon}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Outlined.Edit, contentDescription = "Editar clase", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    OutlinedButton(onClick = onNuevaClase, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Filled.Add, contentDescription = null)
        Text("  Agregar clase")
    }
}
