package co.edu.iub.uninotes.ui.screens.usuarios

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.domain.model.Rol
import co.edu.iub.uninotes.ui.components.BotonPrincipal
import co.edu.iub.uninotes.ui.components.CampoTexto
import co.edu.iub.uninotes.ui.components.CargandoBox
import co.edu.iub.uninotes.ui.components.Desplegable
import co.edu.iub.uninotes.ui.components.ObservarEventos
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.usuarios.UsuarioFormUiState
import co.edu.iub.uninotes.ui.viewModel.usuarios.UsuarioFormViewModel

@Composable
fun UsuarioFormRoute(
    onBack: () -> Unit,
    viewModel: UsuarioFormViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    ObservarEventos(viewModel.eventos, snackbar, onGuardado = onBack)

    UsuarioFormScreen(
        uiState = uiState,
        snackbar = snackbar,
        onBack = onBack,
        onCedula = viewModel::onCedula,
        onNombre = viewModel::onNombre,
        onCorreo = viewModel::onCorreo,
        onRol = viewModel::onRol,
        onPrograma = viewModel::onPrograma,
        onSemestre = viewModel::onSemestre,
        onGuardar = viewModel::guardar
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsuarioFormScreen(
    uiState: UsuarioFormUiState,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onCedula: (String) -> Unit,
    onNombre: (String) -> Unit,
    onCorreo: (String) -> Unit,
    onRol: (Rol) -> Unit,
    onPrograma: (String) -> Unit,
    onSemestre: (String) -> Unit,
    onGuardar: () -> Unit
) {
    Scaffold(
        topBar = { UniTopBar(titulo = if (uiState.esEdicion) "Editar usuario" else "Nuevo usuario", onBack = onBack) },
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
            Text("Rol", style = MaterialTheme.typography.labelLarge)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                Rol.entries.forEachIndexed { i, rol ->
                    SegmentedButton(
                        selected = uiState.rol == rol,
                        onClick = { onRol(rol) },
                        shape = SegmentedButtonDefaults.itemShape(i, Rol.entries.size)
                    ) { Text(rol.etiqueta) }
                }
            }
            if (uiState.esEdicion) {
                Text(
                    "Solo se puede cambiar el rol si el usuario aún no tiene módulos asignados o matriculados.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            CampoTexto(uiState.cedula, onCedula, "Cédula", icono = Icons.Outlined.Badge,
                error = uiState.errorCedula, tipoTeclado = KeyboardType.Number)
            CampoTexto(uiState.nombre, onNombre, "Nombre completo", icono = Icons.Outlined.Person,
                error = uiState.errorNombre)
            CampoTexto(uiState.correo, onCorreo, "Correo (opcional)", icono = Icons.Outlined.Email,
                error = uiState.errorCorreo, tipoTeclado = KeyboardType.Email)

            if (uiState.rol == Rol.ESTUDIANTE) {
                Desplegable(
                    etiqueta = "Programa académico",
                    opciones = uiState.programas,
                    seleccion = uiState.programa.ifBlank { null },
                    texto = { it },
                    onSeleccion = onPrograma,
                    error = uiState.errorPrograma,
                    textoVacio = "Selecciona la carrera"
                )
                CampoTexto(uiState.semestre, onSemestre, "Semestre (opcional)",
                    error = uiState.errorSemestre, tipoTeclado = KeyboardType.Number)
            }

            if (!uiState.esEdicion) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.small)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                    Text(
                        "La contraseña inicial será la cédula. El usuario deberá cambiarla en su primer ingreso.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            BotonPrincipal(
                texto = if (uiState.esEdicion) "Guardar cambios" else "Crear usuario",
                onClick = onGuardar,
                cargando = uiState.guardando,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
