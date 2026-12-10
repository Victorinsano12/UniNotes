package co.edu.iub.uninotes.ui.screens.apuntes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.ui.components.BotonPrincipal
import co.edu.iub.uninotes.ui.components.CampoTexto
import co.edu.iub.uninotes.ui.components.CargandoBox
import co.edu.iub.uninotes.ui.components.Desplegable
import co.edu.iub.uninotes.ui.components.ObservarEventos
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.apuntes.ApunteFormUiState
import co.edu.iub.uninotes.ui.viewModel.apuntes.ApunteFormViewModel

@Composable
fun ApunteFormRoute(
    onBack: () -> Unit,
    onCreado: (Int) -> Unit,
    viewModel: ApunteFormViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    ObservarEventos(viewModel.eventos, snackbar, onGuardado = onBack)
    val alCrear by rememberUpdatedState(onCreado)
    LaunchedEffect(Unit) { viewModel.creado.collect { alCrear(it) } }

    ApunteFormScreen(
        uiState = uiState,
        snackbar = snackbar,
        onBack = onBack,
        onMateria = viewModel::onMateria,
        onTitulo = viewModel::onTitulo,
        onContenido = viewModel::onContenido,
        onGuardar = viewModel::guardar
    )
}

@Composable
fun ApunteFormScreen(
    uiState: ApunteFormUiState,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onMateria: (Materia) -> Unit,
    onTitulo: (String) -> Unit,
    onContenido: (String) -> Unit,
    onGuardar: () -> Unit
) {
    Scaffold(
        topBar = { UniTopBar(titulo = if (uiState.esEdicion) "Editar apunte" else "Nuevo apunte", onBack = onBack) },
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
            CampoTexto(uiState.titulo, onTitulo, "Título", error = uiState.errorTitulo)
            CampoTexto(uiState.contenido, onContenido, "Contenido", unaLinea = false, minLineas = 8)
            if (!uiState.esEdicion) {
                Text(
                    "Después de guardar podrás agregar hasta 5 fotos (cámara o galería).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            BotonPrincipal(
                texto = if (uiState.esEdicion) "Guardar cambios" else "Crear apunte",
                onClick = onGuardar,
                cargando = uiState.guardando,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
