package co.edu.iub.uninotes.ui.screens.calificaciones

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Warning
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.domain.model.ModuloDocente
import co.edu.iub.uninotes.ui.components.ContenidoCarga
import co.edu.iub.uninotes.ui.components.NotaCirculo
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.calificaciones.DocenteModulosUiState
import co.edu.iub.uninotes.ui.util.aColor
import co.edu.iub.uninotes.ui.viewModel.calificaciones.DocenteModulosViewModel

@Composable
fun DocenteModulosRoute(
    onBack: () -> Unit,
    onModulo: (Int) -> Unit,
    viewModel: DocenteModulosViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.cargar() }
    DocenteModulosScreen(uiState, onBack, onModulo, onReintentar = viewModel::cargar)
}

@Composable
fun DocenteModulosScreen(
    uiState: DocenteModulosUiState,
    onBack: () -> Unit,
    onModulo: (Int) -> Unit,
    onReintentar: () -> Unit
) {
    Scaffold(
        topBar = { UniTopBar(titulo = "Mis módulos", subtitulo = "Módulos que dictas este semestre", onBack = onBack) }
    ) { padding ->
        ContenidoCarga(
            cargando = uiState.cargando,
            error = uiState.error,
            estaVacio = uiState.modulos.isEmpty(),
            onReintentar = onReintentar,
            tituloVacio = "No tienes módulos asignados",
            mensajeVacio = "El administrador debe asignarte como docente de un módulo.",
            modifier = Modifier.padding(padding)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.modulos, key = { it.materia.id }) { modulo ->
                    TarjetaModuloDocente(modulo, onClick = { onModulo(modulo.materia.id) })
                }
            }
        }
    }
}

@Composable
private fun TarjetaModuloDocente(modulo: ModuloDocente, onClick: () -> Unit) {
    val materia = modulo.materia
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(6.dp).fillMaxHeight().background(materia.color.aColor()))
            Column(Modifier.padding(16.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            listOfNotNull(materia.codigo, materia.programa ?: "Transversal", materia.semestre?.let { "Sem. $it" })
                                .joinToString(" · "),
                            style = MaterialTheme.typography.labelMedium,
                            color = materia.color.aColor()
                        )
                        Text(materia.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        NotaCirculo(modulo.promedio, materia.notaMinima, tamano = 44.dp)
                        Text("Promedio", style = MaterialTheme.typography.labelSmall)
                    }
                }
                if (modulo.clases.isEmpty()) {
                    Detalle(Icons.Outlined.Schedule, "Sin horario programado")
                } else {
                    modulo.clases.forEach { clase ->
                        Detalle(Icons.Outlined.Schedule, "${clase.diaNombre} ${clase.horaInicio} – ${clase.horaFin} · Salón ${clase.salon}")
                    }
                }
                Detalle(Icons.Outlined.Groups, "${modulo.estudiantes.size} estudiantes matriculados")
                if (modulo.enRiesgo.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                        Text(
                            "${modulo.enRiesgo.size} en riesgo de perder",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Detalle(icono: ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
        Text(texto, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
