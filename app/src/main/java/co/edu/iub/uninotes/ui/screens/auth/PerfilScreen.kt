package co.edu.iub.uninotes.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.domain.model.Usuario
import co.edu.iub.uninotes.ui.components.ConfirmarDialog
import co.edu.iub.uninotes.ui.components.Etiqueta
import co.edu.iub.uninotes.ui.components.ObservarEventos
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.auth.PerfilUiState
import co.edu.iub.uninotes.ui.theme.AmarilloIub
import co.edu.iub.uninotes.ui.theme.AzulIub
import co.edu.iub.uninotes.ui.util.iniciales
import co.edu.iub.uninotes.ui.viewModel.auth.PerfilViewModel

@Composable
fun PerfilRoute(
    onBack: () -> Unit,
    onCambiarPassword: () -> Unit,
    viewModel: PerfilViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    ObservarEventos(viewModel.eventos, snackbar)
    LaunchedEffect(Unit) { viewModel.cargar() }

    PerfilScreen(
        uiState = uiState,
        snackbar = snackbar,
        onBack = onBack,
        onCambiarPassword = onCambiarPassword,
        onCerrarSesion = viewModel::salir
    )
}

@Composable
fun PerfilScreen(
    uiState: PerfilUiState,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onCambiarPassword: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    var confirmarSalida by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { UniTopBar(titulo = "Mi perfil", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (uiState.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
            val usuario = uiState.usuario ?: return@Column

            Box(
                modifier = Modifier.size(96.dp).background(AzulIub, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(usuario.nombre.iniciales(), style = MaterialTheme.typography.headlineMedium, color = AmarilloIub)
            }
            Text(usuario.nombre, style = MaterialTheme.typography.titleLarge)
            Etiqueta(
                usuario.rol.etiqueta,
                colorTexto = MaterialTheme.colorScheme.onPrimaryContainer,
                colorFondo = MaterialTheme.colorScheme.primaryContainer
            )

            DatosUsuario(usuario)

            OutlinedButton(onClick = onCambiarPassword, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.Key, contentDescription = null)
                Text("  Cambiar contraseña")
            }
            OutlinedButton(onClick = { confirmarSalida = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Text("  Cerrar sesión", color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (confirmarSalida) {
        ConfirmarDialog(
            titulo = "Cerrar sesión",
            mensaje = "¿Seguro que quieres salir de UniNotes?",
            textoConfirmar = "Cerrar sesión",
            onConfirmar = { confirmarSalida = false; onCerrarSesion() },
            onCancelar = { confirmarSalida = false }
        )
    }
}

@Composable
private fun DatosUsuario(usuario: Usuario) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(vertical = 8.dp)) {
            Dato(Icons.Outlined.Badge, "Cédula", usuario.cedula)
            HorizontalDivider()
            Dato(Icons.Outlined.Email, "Correo", usuario.correo ?: "Sin registrar")
            if (usuario.programa != null) {
                HorizontalDivider()
                Dato(Icons.Outlined.School, "Programa", usuario.programa)
            }
            if (usuario.semestre != null) {
                HorizontalDivider()
                Dato(Icons.Outlined.Timeline, "Semestre", "${usuario.semestre}")
            }
        }
    }
}

@Composable
private fun Dato(icono: ImageVector, etiqueta: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column {
            Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(valor, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
