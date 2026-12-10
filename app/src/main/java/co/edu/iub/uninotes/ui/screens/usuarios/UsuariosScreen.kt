package co.edu.iub.uninotes.ui.screens.usuarios

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.domain.model.Rol
import co.edu.iub.uninotes.domain.model.Usuario
import co.edu.iub.uninotes.ui.components.ConfirmarDialog
import co.edu.iub.uninotes.ui.components.ContenidoCarga
import co.edu.iub.uninotes.ui.components.Etiqueta
import co.edu.iub.uninotes.ui.components.TarjetaPersona
import co.edu.iub.uninotes.ui.components.ObservarEventos
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.usuarios.UsuariosUiState
import co.edu.iub.uninotes.ui.theme.Advertencia
import co.edu.iub.uninotes.ui.theme.AdvertenciaSuave
import co.edu.iub.uninotes.ui.theme.Peligro
import co.edu.iub.uninotes.ui.theme.PeligroSuave
import co.edu.iub.uninotes.ui.util.iniciales
import co.edu.iub.uninotes.ui.viewModel.usuarios.UsuariosViewModel

@Composable
fun UsuariosRoute(
    onBack: () -> Unit,
    onNuevo: () -> Unit,
    onEditar: (Int) -> Unit,
    viewModel: UsuariosViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    ObservarEventos(viewModel.eventos, snackbar)
    LaunchedEffect(Unit) { viewModel.cargar() }

    UsuariosScreen(
        uiState = uiState,
        snackbar = snackbar,
        onBack = onBack,
        onNuevo = onNuevo,
        onEditar = onEditar,
        onFiltroRol = viewModel::onFiltroRol,
        onBusqueda = viewModel::onBusqueda,
        onReintentar = viewModel::cargar,
        onAlternarEstado = viewModel::alternarEstado,
        onRestablecer = viewModel::restablecer,
        onEliminar = viewModel::eliminar
    )
}

@Composable
fun UsuariosScreen(
    uiState: UsuariosUiState,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onNuevo: () -> Unit,
    onEditar: (Int) -> Unit,
    onFiltroRol: (Rol?) -> Unit,
    onBusqueda: (String) -> Unit,
    onReintentar: () -> Unit,
    onAlternarEstado: (Usuario) -> Unit,
    onRestablecer: (Usuario) -> Unit,
    onEliminar: (Usuario) -> Unit
) {
    var porEliminar by remember { mutableStateOf<Usuario?>(null) }
    var porRestablecer by remember { mutableStateOf<Usuario?>(null) }

    Scaffold(
        topBar = { UniTopBar(titulo = "Usuarios", subtitulo = "Docentes y estudiantes", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNuevo,
                icon = { Icon(Icons.Filled.PersonAdd, contentDescription = null) },
                text = { Text("Nuevo usuario") }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = uiState.busqueda,
                onValueChange = onBusqueda,
                placeholder = { Text("Buscar por nombre o cédula") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp)
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = uiState.filtroRol == null, onClick = { onFiltroRol(null) }, label = { Text("Todos") })
                Rol.entries.forEach { rol ->
                    FilterChip(
                        selected = uiState.filtroRol == rol,
                        onClick = { onFiltroRol(rol) },
                        label = { Text(rol.etiqueta) }
                    )
                }
            }

            ContenidoCarga(
                cargando = uiState.cargando,
                error = uiState.error,
                estaVacio = uiState.usuariosFiltrados.isEmpty(),
                onReintentar = onReintentar,
                tituloVacio = "No hay usuarios",
                mensajeVacio = "Crea un docente o un estudiante con el botón Nuevo usuario."
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            "${uiState.usuariosFiltrados.size} usuarios",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(uiState.usuariosFiltrados, key = { it.id }) { usuario ->
                        TarjetaUsuario(
                            usuario = usuario,
                            onClick = { onEditar(usuario.id) },
                            onAlternarEstado = { onAlternarEstado(usuario) },
                            onRestablecer = { porRestablecer = usuario },
                            onEliminar = { porEliminar = usuario }
                        )
                    }
                }
            }
        }
    }

    porEliminar?.let { usuario ->
        ConfirmarDialog(
            titulo = "Eliminar usuario",
            mensaje = "¿Eliminar a ${usuario.nombre}? Si ya tiene información asociada, el sistema no lo permitirá y deberás desactivarlo.",
            onConfirmar = { onEliminar(usuario); porEliminar = null },
            onCancelar = { porEliminar = null }
        )
    }
    porRestablecer?.let { usuario ->
        ConfirmarDialog(
            titulo = "Restablecer contraseña",
            mensaje = "La contraseña de ${usuario.nombre} volverá a ser su cédula y deberá cambiarla al ingresar.",
            textoConfirmar = "Restablecer",
            peligroso = false,
            onConfirmar = { onRestablecer(usuario); porRestablecer = null },
            onCancelar = { porRestablecer = null }
        )
    }
}

@Composable
private fun TarjetaUsuario(
    usuario: Usuario,
    onClick: () -> Unit,
    onAlternarEstado: () -> Unit,
    onRestablecer: () -> Unit,
    onEliminar: () -> Unit
) {
    var menu by remember { mutableStateOf(false) }
    TarjetaPersona(
        nombre = usuario.nombre,
        detalle = listOfNotNull("C.C. ${usuario.cedula}", usuario.rol.etiqueta, usuario.programa).joinToString(" · "),
        onClick = onClick,
        etiquetas = {
            if (!usuario.activo) Etiqueta("Inactivo", Peligro, PeligroSuave)
            if (usuario.debeCambiarPassword) Etiqueta("Primer ingreso pendiente", Advertencia, AdvertenciaSuave)
        },
        final = {
            Box {
                IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, contentDescription = "Opciones") }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(text = { Text("Editar") }, onClick = { menu = false; onClick() })
                    DropdownMenuItem(
                        text = { Text(if (usuario.activo) "Desactivar" else "Activar") },
                        onClick = { menu = false; onAlternarEstado() }
                    )
                    DropdownMenuItem(text = { Text("Restablecer contraseña") }, onClick = { menu = false; onRestablecer() })
                    DropdownMenuItem(
                        text = { Text("Eliminar", color = MaterialTheme.colorScheme.error) },
                        onClick = { menu = false; onEliminar() }
                    )
                }
            }
        }
    )
}
