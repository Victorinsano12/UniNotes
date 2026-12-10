package co.edu.iub.uninotes.ui.screens.inicio

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import co.edu.iub.uninotes.ui.state.inicio.PanelAdmin
import co.edu.iub.uninotes.ui.state.inicio.PanelDocente
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AssignmentInd
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CoPresent
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Grade
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Grading
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.domain.model.Horario
import co.edu.iub.uninotes.domain.model.Rol
import co.edu.iub.uninotes.navigation.Rutas
import co.edu.iub.uninotes.ui.state.inicio.InicioUiState
import co.edu.iub.uninotes.ui.theme.AmarilloIub
import co.edu.iub.uninotes.ui.theme.AzulIub
import co.edu.iub.uninotes.ui.theme.AzulIubClaro
import co.edu.iub.uninotes.ui.util.aColor
import co.edu.iub.uninotes.ui.util.formatoFechaHora
import co.edu.iub.uninotes.ui.util.formatoNota
import co.edu.iub.uninotes.ui.util.iniciales
import co.edu.iub.uninotes.ui.viewModel.inicio.InicioViewModel

private data class ModuloMenu(
    val titulo: String,
    val descripcion: String,
    val icono: ImageVector,
    val ruta: String
)

private fun modulosPara(rol: Rol): List<ModuloMenu> = when (rol) {
    Rol.ADMIN -> listOf(
        ModuloMenu("Usuarios", "Docentes y estudiantes", Icons.Outlined.Group, Rutas.USUARIOS),
        ModuloMenu("Módulos", "Catálogo por carrera", Icons.AutoMirrored.Outlined.MenuBook, Rutas.MATERIAS),
        ModuloMenu("Asignar docentes", "Quién dicta cada módulo", Icons.Outlined.CoPresent, Rutas.ASIGNAR_DOCENTES),
        ModuloMenu("Matrículas", "Asignar módulos por cédula", Icons.Outlined.AssignmentInd, Rutas.MATRICULAS),
        ModuloMenu("Programar horarios", "Día, hora y salón de cada módulo", Icons.Outlined.CalendarMonth, Rutas.HORARIO)
    )
    Rol.DOCENTE -> listOf(
        ModuloMenu("Mis módulos", "Horario y estudiantes", Icons.AutoMirrored.Outlined.MenuBook, Rutas.DOCENTE_MODULOS),
        ModuloMenu("Mis estudiantes", "Promedios y quién va en riesgo", Icons.Outlined.Groups, Rutas.MIS_ESTUDIANTES),
        ModuloMenu("Calificaciones", "Notas de los 3 cortes", Icons.Outlined.Grading, Rutas.DOCENTE_MATERIAS),
        ModuloMenu("Actividades", "Tareas, entregas y exámenes", Icons.AutoMirrored.Outlined.Assignment, Rutas.ACTIVIDADES_DOCENTE),
        ModuloMenu("Mi horario", "Clases de la semana", Icons.Outlined.CalendarMonth, Rutas.HORARIO)
    )
    Rol.ESTUDIANTE -> listOf(
        ModuloMenu("Mis módulos", "Lo que tienes matriculado", Icons.AutoMirrored.Outlined.MenuBook, Rutas.MIS_MODULOS),
        ModuloMenu("Mis notas", "Notas y promedio", Icons.Outlined.Grade, Rutas.MIS_NOTAS),
        ModuloMenu("Proyección", "¿Cuánto necesito?", Icons.AutoMirrored.Outlined.TrendingUp, Rutas.PROYECCION),
        ModuloMenu("Actividades", "Pendientes y entregas", Icons.Outlined.TaskAlt, Rutas.MIS_ACTIVIDADES),
        ModuloMenu("Apuntes", "Notas de clase y fotos", Icons.Outlined.EditNote, Rutas.APUNTES),
        ModuloMenu("Mi horario", "Clases de la semana", Icons.Outlined.CalendarMonth, Rutas.HORARIO)
    )
}

@Composable
fun InicioRoute(
    onNavegar: (String) -> Unit,
    viewModel: InicioViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.cargar() }
    InicioScreen(uiState = uiState, onNavegar = onNavegar, onRecargar = viewModel::cargar)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioScreen(uiState: InicioUiState, onNavegar: (String) -> Unit, onRecargar: () -> Unit) {
    val usuario = uiState.usuario ?: return
    Scaffold { padding ->
      PullToRefreshBox(
          isRefreshing = uiState.cargando,
          onRefresh = onRecargar,
          modifier = Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())
      ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Encabezado(
                nombre = usuario.nombre,
                detalle = listOfNotNull(usuario.rol.etiqueta, usuario.programa).joinToString(" · "),
                onPerfil = { onNavegar(Rutas.PERFIL) }
            )

            if (usuario.rol == Rol.ADMIN) {
                uiState.panelAdmin?.let { PanelAdministrador(it, onNavegar) }
            }

            if (usuario.rol == Rol.DOCENTE) {
                uiState.panelDocente?.let { PanelDelDocente(it, onNavegar) }
            }

            if (usuario.rol == Rol.ESTUDIANTE) {
                ResumenEstudiante(uiState, onNavegar)
                MisModulosSeccion(uiState, onNavegar)
            }

            if (usuario.rol != Rol.ADMIN) {
                Titulo("Tus clases de hoy")
                ClasesDeHoy(uiState)
            }

            Titulo("Menú")
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                modulosPara(usuario.rol).chunked(2).forEach { fila ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        fila.forEach { modulo ->
                            TarjetaModulo(modulo, Modifier.weight(1f)) { onNavegar(modulo.ruta) }
                        }
                        if (fila.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
      }
    }
}

@Composable
private fun Encabezado(nombre: String, detalle: String, onPerfil: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(listOf(AzulIub, AzulIubClaro)),
                RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            )
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("UniNotes", style = MaterialTheme.typography.labelLarge, color = AmarilloIub)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Hola, ${nombre.split(" ").first()}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Text(detalle, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
            }
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(AmarilloIub, CircleShape)
                    .clickable(onClick = onPerfil),
                contentAlignment = Alignment.Center
            ) {
                Text(nombre.iniciales(), style = MaterialTheme.typography.titleMedium, color = AzulIub)
            }
        }
    }
}

@Composable
private fun Titulo(texto: String) {
    Text(
        texto,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 12.dp)
    )
}

@Composable
private fun ClasesDeHoy(uiState: InicioUiState) {
    if (!uiState.cargandoClases && uiState.clasesHoy.isEmpty()) {
        Text(
            "Hoy no tienes clases programadas.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        return
    }
    LazyRow(
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(uiState.clasesHoy, key = { it.id }) { clase -> TarjetaClase(clase) }
    }
}

@Composable
private fun TarjetaClase(clase: Horario) {
    Card(
        modifier = Modifier.width(220.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(Modifier.height(96.dp)) {
            Box(Modifier.width(6.dp).fillMaxHeight().background(clase.color.aColor()))
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("${clase.horaInicio} – ${clase.horaFin}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(clase.materiaNombre, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("Salón ${clase.salon}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun TarjetaModulo(modulo: ModuloMenu, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier.height(140.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier.size(44.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(modulo.icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Column {
                Text(modulo.titulo, style = MaterialTheme.typography.titleMedium)
                Text(
                    modulo.descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ResumenEstudiante(uiState: InicioUiState, onNavegar: (String) -> Unit) {
    Titulo("Tu resumen")
    Row(
        modifier = Modifier.padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Indicador(
            valor = uiState.promedio?.formatoNota() ?: "—",
            etiqueta = "Promedio",
            modifier = Modifier.weight(1f),
            onClick = { onNavegar(Rutas.MIS_NOTAS) }
        )
        Indicador(
            valor = "${uiState.creditos}",
            etiqueta = "Créditos",
            modifier = Modifier.weight(1f),
            onClick = { onNavegar(Rutas.MIS_NOTAS) }
        )
        Indicador(
            valor = "${uiState.pendientes}",
            etiqueta = "Pendientes",
            modifier = Modifier.weight(1f),
            onClick = { onNavegar(Rutas.MIS_ACTIVIDADES) }
        )
    }
    uiState.proximaActividad?.let { actividad ->
        Card(
            onClick = { onNavegar(Rutas.MIS_ACTIVIDADES) },
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(Modifier.padding(14.dp)) {
                Text(
                    "Próxima entrega · ${actividad.tipo.etiqueta}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    actividad.titulo,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${actividad.materiaNombre} · ${actividad.fechaLimite.formatoFechaHora()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun Indicador(valor: String, etiqueta: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(valor, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
@Composable
private fun PanelAdministrador(panel: PanelAdmin, onNavegar: (String) -> Unit) {
    Titulo("Resumen general")
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Indicador("${panel.estudiantes}", "Estudiantes", Modifier.weight(1f)) { onNavegar(Rutas.USUARIOS) }
            Indicador("${panel.docentes}", "Docentes", Modifier.weight(1f)) { onNavegar(Rutas.USUARIOS) }
            Indicador("${panel.carreras}", "Carreras", Modifier.weight(1f)) { onNavegar(Rutas.MATERIAS) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Indicador("${panel.modulos}", "Módulos", Modifier.weight(1f)) { onNavegar(Rutas.MATERIAS) }
            Indicador("${panel.modulosSinDocente}", "Sin docente", Modifier.weight(1f)) { onNavegar(Rutas.ASIGNAR_DOCENTES) }
            Indicador("${panel.usuariosInactivos}", "Inactivos", Modifier.weight(1f)) { onNavegar(Rutas.USUARIOS) }
        }
        if (panel.modulosSinDocente > 0) {
            Card(
                onClick = { onNavegar(Rutas.ASIGNAR_DOCENTES) },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${panel.modulosSinDocente} módulos sin docente",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            "Toca para asignarlos",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
        }
    }
}

@Composable
private fun MisModulosSeccion(uiState: InicioUiState, onNavegar: (String) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { Titulo("Mis módulos matriculados") }
        if (uiState.misModulos.isNotEmpty()) {
            TextButton(onClick = { onNavegar(Rutas.MIS_MODULOS) }, modifier = Modifier.padding(end = 8.dp, top = 12.dp)) {
                Text("Ver todos")
            }
        }
    }
    if (uiState.misModulos.isEmpty()) {
        Text(
            "Aún no tienes módulos matriculados.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        return
    }
    LazyRow(
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(uiState.misModulos, key = { it.id }) { modulo ->
            Card(
                onClick = { onNavegar(Rutas.MIS_MODULOS) },
                modifier = Modifier.width(180.dp),
                colors = CardDefaults.cardColors(containerColor = modulo.color.aColor())
            ) {
                Column(Modifier.padding(14.dp).height(92.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Text(modulo.codigo, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.8f))
                    Text(modulo.nombre, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("${modulo.creditos} créditos", style = MaterialTheme.typography.labelSmall, color = AmarilloIub)
                }
            }
        }
    }
}
@Composable
private fun PanelDelDocente(panel: PanelDocente, onNavegar: (String) -> Unit) {
    Titulo("Tu resumen")
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Indicador("${panel.modulos}", "Módulos", Modifier.weight(1f)) { onNavegar(Rutas.DOCENTE_MODULOS) }
            Indicador("${panel.estudiantes}", "Estudiantes", Modifier.weight(1f)) { onNavegar(Rutas.MIS_ESTUDIANTES) }
            Indicador("${panel.sinNotas}", "Sin notas", Modifier.weight(1f)) { onNavegar(Rutas.DOCENTE_MATERIAS) }
        }
        if (panel.enRiesgo > 0) {
            Card(
                onClick = { onNavegar(Rutas.MIS_ESTUDIANTES) },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${panel.enRiesgo} estudiantes en riesgo",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            "Van por debajo de 3.0. Toca para verlos.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                        )
                    }
                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
        }
    }
}
