package co.edu.iub.uninotes.ui.screens.apuntes

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.domain.model.Apunte
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.ui.components.ContenidoCarga
import co.edu.iub.uninotes.ui.components.PuntoColor
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.apuntes.ApuntesUiState
import co.edu.iub.uninotes.ui.util.aColor
import co.edu.iub.uninotes.ui.util.formatoFechaHora
import co.edu.iub.uninotes.ui.viewModel.apuntes.ApuntesViewModel
import coil3.compose.AsyncImage

@Composable
fun ApuntesRoute(
    onBack: () -> Unit,
    onNuevo: () -> Unit,
    onApunte: (Int) -> Unit,
    viewModel: ApuntesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.cargar() }

    ApuntesScreen(
        uiState = uiState,
        onBack = onBack,
        onNuevo = onNuevo,
        onApunte = onApunte,
        onBusqueda = viewModel::onBusqueda,
        onFiltroMateria = viewModel::onFiltroMateria,
        onReintentar = viewModel::cargar
    )
}

@Composable
fun ApuntesScreen(
    uiState: ApuntesUiState,
    onBack: () -> Unit,
    onNuevo: () -> Unit,
    onApunte: (Int) -> Unit,
    onBusqueda: (String) -> Unit,
    onFiltroMateria: (Materia?) -> Unit,
    onReintentar: () -> Unit
) {
    Scaffold(
        topBar = { UniTopBar(titulo = "Mis apuntes", subtitulo = "Notas de clase con fotos", onBack = onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNuevo,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Nuevo apunte") }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = uiState.busqueda,
                onValueChange = onBusqueda,
                placeholder = { Text("Buscar en título o contenido") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp)
            )
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = uiState.filtroMateria == null, onClick = { onFiltroMateria(null) }, label = { Text("Todas") })
                uiState.materias.forEach { m ->
                    FilterChip(
                        selected = uiState.filtroMateria?.id == m.id,
                        onClick = { onFiltroMateria(m) },
                        leadingIcon = { PuntoColor(m.color.aColor(), tamano = 8.dp) },
                        label = { Text(m.codigo) }
                    )
                }
            }
            ContenidoCarga(
                cargando = uiState.cargando,
                error = uiState.error,
                estaVacio = uiState.apuntes.isEmpty(),
                onReintentar = onReintentar,
                tituloVacio = if (uiState.busqueda.isBlank()) "Sin apuntes" else "Sin resultados",
                mensajeVacio = if (uiState.busqueda.isBlank()) "Toma apuntes de tus clases y agrega fotos del tablero."
                else "Ningún apunte coincide con \"${uiState.busqueda}\"."
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.apuntes, key = { it.id }) { apunte ->
                        TarjetaApunte(apunte, onClick = { onApunte(apunte.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaApunte(apunte: Apunte, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PuntoColor(apunte.color.aColor(), tamano = 8.dp)
                    Text(apunte.materiaNombre, style = MaterialTheme.typography.labelMedium, color = apunte.color.aColor())
                }
                Text(apunte.titulo, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (apunte.contenido.isNotBlank()) {
                    Text(
                        apunte.contenido,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        apunte.actualizadoEn.formatoFechaHora(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (apunte.fotos.isNotEmpty()) {
                        Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${apunte.fotos.size}", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            apunte.fotos.firstOrNull()?.let { foto ->
                AsyncImage(
                    model = foto.url,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(10.dp))
                )
            }
        }
    }
}
