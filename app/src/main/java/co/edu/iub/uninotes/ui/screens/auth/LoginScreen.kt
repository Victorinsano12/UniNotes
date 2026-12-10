package co.edu.iub.uninotes.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.ui.components.BotonPrincipal
import co.edu.iub.uninotes.ui.components.CampoPassword
import co.edu.iub.uninotes.ui.components.CampoTexto
import co.edu.iub.uninotes.ui.components.ObservarEventos
import co.edu.iub.uninotes.ui.state.auth.LoginUiState
import co.edu.iub.uninotes.ui.theme.AmarilloIub
import co.edu.iub.uninotes.ui.theme.AzulIub
import co.edu.iub.uninotes.ui.theme.AzulIubClaro
import co.edu.iub.uninotes.ui.viewModel.auth.LoginViewModel

@Composable
fun LoginRoute(
    onIngreso: (primerIngreso: Boolean) -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    ObservarEventos(viewModel.eventos, snackbar, onGuardado = { onIngreso(viewModel.uiState.value.primerIngreso) })

    LoginScreen(
        uiState = uiState,
        snackbar = snackbar,
        onCedulaChange = viewModel::onCedulaChange,
        onPasswordChange = viewModel::onPasswordChange,
        onIngresar = viewModel::ingresar
    )
}

@Composable
fun LoginScreen(
    uiState: LoginUiState,
    snackbar: SnackbarHostState,
    onCedulaChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onIngresar: () -> Unit
) {
    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(AzulIub, AzulIubClaro, MaterialTheme.colorScheme.background)))
                .padding(padding)
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(32.dp))
                Box(
                    modifier = Modifier.size(84.dp).background(AmarilloIub, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.School, contentDescription = null, tint = AzulIub, modifier = Modifier.size(46.dp))
                }
                Spacer(Modifier.height(16.dp))
                Text("UniNotes", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Text(
                    "Tus notas, horario y actividades en un solo lugar",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(32.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Iniciar sesión", style = MaterialTheme.typography.titleLarge)
                        CampoTexto(
                            valor = uiState.cedula,
                            onCambio = onCedulaChange,
                            etiqueta = "Cédula",
                            icono = Icons.Outlined.Badge,
                            error = uiState.errorCedula,
                            tipoTeclado = KeyboardType.Number
                        )
                        CampoPassword(
                            valor = uiState.password,
                            onCambio = onPasswordChange,
                            etiqueta = "Contraseña",
                            icono = Icons.Outlined.Lock,
                            error = uiState.errorPassword
                        )
                        BotonPrincipal(texto = "Ingresar", onClick = onIngresar, cargando = uiState.cargando)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.small)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                            Text(
                                "¿Es tu primer ingreso? Tu contraseña es tu número de cédula.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}
