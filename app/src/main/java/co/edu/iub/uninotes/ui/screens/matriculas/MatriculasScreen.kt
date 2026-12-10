package co.edu.iub.uninotes.ui.screens.matriculas

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.School
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.domain.model.Matricula
import co.edu.iub.uninotes.domain.model.MatriculasEstudiante
import co.edu.iub.uninotes.domain.model.Usuario
import co.edu.iub.uninotes.ui.components.CampoTexto
import co.edu.iub.uninotes.ui.components.CargandoBox
import co.edu.iub.uninotes.ui.components.ConfirmarDialog
import co.edu.iub.uninotes.ui.components.Desplegable
import co.edu.iub.uninotes.ui.components.ErrorBox
import co.edu.iub.uninotes.ui.components.FiltroProgramas
import co.edu.iub.uninotes.ui.components.ObservarEventos
import co.edu.iub.uninotes.ui.components.TarjetaMateria
import co.edu.iub.uninotes.ui.components.TarjetaPersona
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.components.VacioBox
import co.edu.iub.uninotes.ui.state.matriculas.InscripcionDialogo
import co.edu.iub.uninotes.ui.state.matriculas.MatriculasUiState
import co.edu.iub.uninotes.ui.theme.AmarilloIub
import co.edu.iub.uninotes.ui.theme.AzulIub
import co.edu.iub.uninotes.ui.util.iniciales
import co.edu.iub.uninotes.ui.viewModel.matriculas.MatriculasViewModel

@Composable
fun MatriculasRoute(
    onBack: () -> Unit,
    viewModel: MatriculasViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    ObservarEventos(viewModel.eventos, snackbar)

    MatriculasScreen(
        uiState = uiState,
        snackbar = snackbar,
        onBack = onBack,
        onCedula = viewModel::onCedula,
        onBuscar = viewModel::buscar,
        onSeleccionar = viewModel::seleccionar,
        onAbrirInscripcion = viewModel::abrirInscripcion,
        onCerrarInscripcion = viewModel::cerrarInscripcion,
        onInscripcion = viewModel::onInscripcion,
        onInscribir = viewModel::inscribir,
        onAbrirCatalogo = viewModel::abrirCatalogo,
        onCerrarCatalogo = viewModel::cerrarCatalogo,
        onFiltroCatalogo = viewModel::onFiltroCatalogo,
        onBusquedaCatalogo = viewModel::onBusquedaCatalogo,
        onMatricular = viewModel::matricular,
        onRetirar = viewModel::retirar
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatriculasScreen(
    uiState: MatriculasUiState,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onCedula: (String) -> Unit,
    onBuscar: () -> Unit,
    onSeleccionar: (Usuario) -> Unit,
    onAbrirInscripcion: () -> Unit,
    onCerrarInscripcion: () -> Unit,
    onInscripcion: ((InscripcionDialogo) -> InscripcionDialogo) -> Unit,
    onInscribir: () -> Unit,
    onAbrirCatalogo: () -> Unit,
    onCerrarCatalogo: () -> Unit,
    onFiltroCatalogo: (String?) -> Unit,
    onBusquedaCatalogo: (String) -> Unit,
    onMatricular: (Materia) -> Unit,
    onRetirar: (Matricula) -> Unit
) {
    var porRetirar by remember { mutableStateOf<Matricula?>(null) }
    val focusManager = LocalFocusManager.current
    val teclado = LocalSoftwareKeyboardController.current

    fun cerrarTeclado() {
        focusManager.clearFocus()
        teclado?.hide()
    }

    Scaffold(
        topBar = { UniTopBar(titulo = "Matrículas", subtitulo = "Asignar módulos por cédula", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            if (uiState.resultado != null) {
                ExtendedFloatingActionButton(
                    onClick = onAbrirCatalogo,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Matricular módulo") }
                )
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .pointerInput(Unit) { detectTapGestures(onTap = { cerrarTeclado() }) }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = uiState.cedula,
                    onValueChange = onCedula,
                    label = { Text("Cédula o nombre del estudiante") },
                    leadingIcon = { Icon(Icons.Outlined.Badge, contentDescription = null) },
                    isError = uiState.errorCedula != null,
                    supportingText = uiState.errorCedula?.let { { Text(it) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { cerrarTeclado(); onBuscar() }),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1f)
                )
                FilledIconButton(onClick = { cerrarTeclado(); onBuscar() }, modifier = Modifier.size(52.dp)) {
                    Icon(Icons.Outlined.Search, contentDescription = "Buscar")
                }
            }
            if (uiState.procesando) LinearProgressIndicator(Modifier.fillMaxWidth())

            val resultado = uiState.resultado
            when {
                uiState.buscando -> CargandoBox()
                uiState.sugerencias.isNotEmpty() -> Sugerencias(uiState.sugerencias) { cerrarTeclado(); onSeleccionar(it) }
                uiState.error != null -> NoEncontrado(uiState.error, onInscribir = { cerrarTeclado(); onAbrirInscripcion() })
                resultado == null -> Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    VacioBox(
                        titulo = "Busca un estudiante",
                        mensaje = "Escribe la cédula o el nombre: verás los estudiantes que coinciden mientras escribes.",
                        icono = Icons.Outlined.PersonSearch
                    )
                    OutlinedButton(onClick = { cerrarTeclado(); onAbrirInscripcion() }) {
                        Icon(Icons.Outlined.PersonAdd, contentDescription = null)
                        Text("  Inscribir estudiante nuevo")
                    }
                }
                else -> ResultadoEstudiante(resultado, onRetirar = { porRetirar = it })
            }
        }
    }

    if (uiState.mostrarCatalogo) {
        ModalBottomSheet(onDismissRequest = onCerrarCatalogo) {
            Text(
                "Elige el módulo a matricular",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
            OutlinedTextField(
                value = uiState.busquedaCatalogo,
                onValueChange = onBusquedaCatalogo,
                placeholder = { Text("Buscar módulo (ej. calculo)") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
            )
            FiltroProgramas(uiState.programas, uiState.filtroCatalogo, onFiltroCatalogo, Modifier.padding(bottom = 8.dp))
            if (uiState.disponibles.isEmpty()) {
                Text(
                    "No hay más módulos disponibles en esta carrera.",
                    modifier = Modifier.padding(20.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.disponibles, key = { it.id }) { materia ->
                    TarjetaMateria(materia, onClick = { onMatricular(materia) })
                }
            }
        }
    }

    uiState.inscripcion?.let { dialogo ->
        InscribirDialog(dialogo, uiState.programas, onInscripcion, onInscribir, onCerrarInscripcion)
    }

    porRetirar?.let { matricula ->
        ConfirmarDialog(
            titulo = "Retirar módulo",
            mensaje = "¿Retirar ${matricula.materia.nombre}? No se puede retirar si el estudiante ya tiene notas en él.",
            textoConfirmar = "Retirar",
            onConfirmar = { onRetirar(matricula); porRetirar = null },
            onCancelar = { porRetirar = null }
        )
    }
}

@Composable
private fun Sugerencias(estudiantes: List<Usuario>, onSeleccionar: (Usuario) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(estudiantes, key = { it.id }) { estudiante ->
            TarjetaPersona(
                nombre = estudiante.nombre,
                detalle = listOfNotNull("C.C. ${estudiante.cedula}", estudiante.programa).joinToString(" · "),
                onClick = { onSeleccionar(estudiante) }
            )
        }
    }
}

@Composable
private fun NoEncontrado(mensaje: String, onInscribir: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        VacioBox(titulo = "No encontrado", mensaje = mensaje, icono = Icons.Outlined.PersonSearch)
        OutlinedButton(onClick = onInscribir) {
            Icon(Icons.Outlined.PersonAdd, contentDescription = null)
            Text("  Inscribir con esta cédula")
        }
    }
}

@Composable
private fun InscribirDialog(
    dialogo: InscripcionDialogo,
    programas: List<String>,
    onCambio: ((InscripcionDialogo) -> InscripcionDialogo) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Inscribir estudiante") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoTexto(
                    valor = dialogo.cedula,
                    onCambio = { v -> onCambio { it.copy(cedula = v.filter(Char::isDigit).take(10), errorCedula = null) } },
                    etiqueta = "Cédula",
                    error = dialogo.errorCedula,
                    tipoTeclado = KeyboardType.Number
                )
                CampoTexto(
                    valor = dialogo.nombre,
                    onCambio = { v -> onCambio { it.copy(nombre = v, errorNombre = null) } },
                    etiqueta = "Nombre completo",
                    error = dialogo.errorNombre
                )
                Desplegable(
                    etiqueta = "Carrera",
                    opciones = programas,
                    seleccion = dialogo.programa,
                    texto = { it },
                    onSeleccion = { p -> onCambio { it.copy(programa = p, errorPrograma = null) } },
                    error = dialogo.errorPrograma
                )
                CampoTexto(
                    valor = dialogo.semestre,
                    onCambio = { v -> onCambio { it.copy(semestre = v.filter(Char::isDigit).take(2)) } },
                    etiqueta = "Semestre",
                    tipoTeclado = KeyboardType.Number
                )
                Text(
                    "Ingresará con su cédula como usuario y contraseña, y deberá cambiarla en el primer ingreso.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onGuardar, enabled = !dialogo.guardando) {
                Text(if (dialogo.guardando) "Inscribiendo..." else "Inscribir")
            }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}

@Composable
private fun ResultadoEstudiante(resultado: MatriculasEstudiante, onRetirar: (Matricula) -> Unit) {
    val estudiante = resultado.estudiante
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { TarjetaEstudiante(resultado) }
        item {
            Text(
                "Módulos matriculados (${resultado.matriculas.size})",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        if (resultado.matriculas.isEmpty()) {
            item {
                Text(
                    "Todavía no tiene módulos. Usa el botón Matricular módulo.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(resultado.matriculas, key = { it.id }) { matricula ->
            TarjetaMateria(
                materia = matricula.materia,
                onClick = {},
                accion = {
                    IconButton(onClick = { onRetirar(matricula) }) {
                        Icon(Icons.Outlined.RemoveCircleOutline, contentDescription = "Retirar", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    }
}

@Composable
private fun TarjetaEstudiante(resultado: MatriculasEstudiante) {
    val estudiante = resultado.estudiante
    val disponibles = (resultado.creditosMaximos - resultado.creditosMatriculados).coerceAtLeast(0)
    val avance by animateFloatAsState(
        targetValue = resultado.creditosMatriculados.toFloat() / resultado.creditosMaximos,
        animationSpec = tween(700),
        label = "avanceCreditos"
    )
    Card(shape = MaterialTheme.shapes.large, elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(AzulIub, AzulIub.copy(alpha = 0.85f), Color(0xFF2E4A7D))))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .border(3.dp, AmarilloIub, CircleShape)
                        .padding(5.dp)
                        .background(AmarilloIub, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(estudiante.nombre.iniciales(), color = AzulIub, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(estudiante.nombre, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("C.C. ${estudiante.cedula}", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                estudiante.programa?.let { DatoChip(Icons.Outlined.School, it) }
                estudiante.semestre?.let { DatoChip(Icons.Outlined.Layers, "Sem. $it") }
            }
            Row(Modifier.fillMaxWidth()) {
                Indicador("${resultado.matriculas.size}", "Módulos", Modifier.weight(1f))
                Indicador("${resultado.creditosMatriculados}", "Créditos", Modifier.weight(1f))
                Indicador("$disponibles", "Disponibles", Modifier.weight(1f))
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LinearProgressIndicator(
                    progress = { avance },
                    color = AmarilloIub,
                    trackColor = Color.White.copy(alpha = 0.2f),
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier.fillMaxWidth().height(8.dp)
                )
                Text(
                    "${resultado.creditosMatriculados} de ${resultado.creditosMaximos} créditos permitidos",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun DatoChip(icono: ImageVector, texto: String) {
    Row(
        Modifier
            .background(Color.White.copy(alpha = 0.15f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icono, contentDescription = null, tint = AmarilloIub, modifier = Modifier.size(16.dp))
        Text(texto, style = MaterialTheme.typography.labelMedium, color = Color.White, maxLines = 1)
    }
}

@Composable
private fun Indicador(valor: String, etiqueta: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(valor, style = MaterialTheme.typography.headlineSmall, color = AmarilloIub, fontWeight = FontWeight.Bold)
        Text(etiqueta, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
    }
}
