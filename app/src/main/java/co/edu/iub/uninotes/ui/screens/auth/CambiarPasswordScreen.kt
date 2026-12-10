package co.edu.iub.uninotes.ui.screens.auth

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import co.edu.iub.uninotes.ui.components.BotonPrincipal
import co.edu.iub.uninotes.ui.components.CampoPassword
import co.edu.iub.uninotes.ui.components.ObservarEventos
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.auth.CambiarPasswordUiState
import co.edu.iub.uninotes.ui.theme.Exito
import co.edu.iub.uninotes.ui.viewModel.auth.CambiarPasswordViewModel

@Composable
fun CambiarPasswordRoute(
    obligatorio: Boolean,
    onListo: () -> Unit,
    onBack: () -> Unit,
    viewModel: CambiarPasswordViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    ObservarEventos(viewModel.eventos, snackbar, onGuardado = onListo)

    CambiarPasswordScreen(
        uiState = uiState,
        obligatorio = obligatorio,
        snackbar = snackbar,
        onActualChange = viewModel::onActualChange,
        onNuevaChange = viewModel::onNuevaChange,
        onConfirmarChange = viewModel::onConfirmarChange,
        onGuardar = viewModel::guardar,
        onBack = onBack,
        onSalir = viewModel::salir
    )
}

@Composable
fun CambiarPasswordScreen(
    uiState: CambiarPasswordUiState,
    obligatorio: Boolean,
    snackbar: SnackbarHostState,
    onActualChange: (String) -> Unit,
    onNuevaChange: (String) -> Unit,
    onConfirmarChange: (String) -> Unit,
    onGuardar: () -> Unit,
    onBack: () -> Unit,
    onSalir: () -> Unit
) {
    Scaffold(
        topBar = {
            UniTopBar(
                titulo = if (obligatorio) "Crea tu contraseña" else "Cambiar contraseña",
                onBack = if (obligatorio) null else onBack,
                acciones = {
                    if (obligatorio) {
                        IconButton(onClick = onSalir) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión")
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (obligatorio) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.medium)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Outlined.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                    Text(
                        "Es tu primer ingreso. Por seguridad, cambia la contraseña inicial (tu cédula) por una nueva.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            CampoPassword(
                valor = uiState.actual,
                onCambio = onActualChange,
                etiqueta = if (obligatorio) "Contraseña actual (tu cédula)" else "Contraseña actual",
                icono = Icons.Outlined.Lock,
                error = uiState.errorActual
            )
            CampoPassword(
                valor = uiState.nueva,
                onCambio = onNuevaChange,
                etiqueta = "Nueva contraseña",
                icono = Icons.Outlined.Key,
                error = uiState.errorNueva
            )
            CampoPassword(
                valor = uiState.confirmar,
                onCambio = onConfirmarChange,
                etiqueta = "Confirma la nueva contraseña",
                icono = Icons.Outlined.Key,
                error = uiState.errorConfirmar
            )

            Text("Tu contraseña debe tener:", style = MaterialTheme.typography.titleSmall)
            Requisito("Mínimo 8 caracteres", uiState.cumpleLongitud)
            Requisito("Una letra mayúscula (A-Z)", uiState.tieneMayuscula)
            Requisito("Una letra minúscula (a-z)", uiState.tieneMinuscula)
            Requisito("Un número (0-9)", uiState.tieneNumero)
            Requisito("Un símbolo, por ejemplo ! @ # $ %", uiState.tieneSimbolo)
            Requisito("Sin espacios", uiState.sinEspacios)
            Requisito("Las dos contraseñas coinciden", uiState.coinciden)
            Requisito("No puede ser tu número de cédula", null)

            BotonPrincipal(texto = "Guardar contraseña", onClick = onGuardar, cargando = uiState.guardando)
        }
    }
}

@Composable
private fun Requisito(texto: String, cumple: Boolean?) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
            if (cumple == true) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
            contentDescription = null,
            tint = if (cumple == true) Exito else MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(18.dp)
        )
        Text(texto, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
