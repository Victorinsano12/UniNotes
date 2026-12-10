package co.edu.iub.uninotes.ui.screens.horario

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import co.edu.iub.uninotes.domain.model.DIAS_SEMANA
import co.edu.iub.uninotes.domain.model.Horario
import co.edu.iub.uninotes.ui.components.ContenidoCarga
import co.edu.iub.uninotes.ui.components.Etiqueta
import co.edu.iub.uninotes.ui.components.UniTopBar
import co.edu.iub.uninotes.ui.state.horario.HorarioUiState
import co.edu.iub.uninotes.ui.theme.Exito
import co.edu.iub.uninotes.ui.theme.ExitoSuave
import co.edu.iub.uninotes.ui.theme.Informacion
import co.edu.iub.uninotes.ui.theme.InformacionSuave
import co.edu.iub.uninotes.ui.util.aColor
import co.edu.iub.uninotes.ui.viewModel.horario.HorarioViewModel
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HorarioRoute(
    onBack: () -> Unit,
    onNueva: () -> Unit,
    onEditar: (Int) -> Unit,
    viewModel: HorarioViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.cargar() }

    HorarioScreen(
        uiState = uiState,
        onBack = onBack,
        onNueva = onNueva,
        onEditar = onEditar,
        onDia = viewModel::seleccionarDia,
        onReintentar = viewModel::cargar
    )
}

private fun fechaDe(dia: Int): LocalDate {
    val hoy = LocalDate.now()
    return hoy.plusDays((dia - hoy.dayOfWeek.value).toLong())
}

private val formatoEncabezado = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale.forLanguageTag("es-CO"))

@Composable
fun HorarioScreen(
    uiState: HorarioUiState,
    onBack: () -> Unit,
    onNueva: () -> Unit,
    onEditar: (Int) -> Unit,
    onDia: (Int) -> Unit,
    onReintentar: () -> Unit
) {
    val esHoy = fechaDe(uiState.diaSeleccionado) == LocalDate.now()
    Scaffold(
        topBar = {
            UniTopBar(
                titulo = if (uiState.esAdmin) "Programar horarios" else "Mi horario",
                subtitulo = if (uiState.esAdmin) "Toca una clase para editarla" else "Tus clases de la semana",
                onBack = onBack
            )
        },
        floatingActionButton = {
            if (uiState.esAdmin) {
                ExtendedFloatingActionButton(
                    onClick = onNueva,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Nueva clase") }
                )
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            FranjaSemana(uiState, onDia)

            val cantidad = uiState.clasesDelDia.size
            Text(
                text = (if (esHoy) "Hoy, " else "") + fechaDe(uiState.diaSeleccionado).format(formatoEncabezado),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)
            )
            Text(
                text = when (cantidad) {
                    0 -> "Sin clases"
                    1 -> "1 clase"
                    else -> "$cantidad clases"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            ContenidoCarga(
                cargando = uiState.cargando,
                error = uiState.error,
                estaVacio = uiState.clasesDelDia.isEmpty(),
                onReintentar = onReintentar,
                tituloVacio = "Sin clases el ${DIAS_SEMANA[uiState.diaSeleccionado]?.lowercase()}",
                mensajeVacio = if (uiState.esAdmin) "Agrega una clase con el botón Nueva clase." else "Disfruta tu día libre."
            ) {
                val ahora = LocalTime.now()
                val clases = uiState.clasesDelDia.sortedBy { it.horaInicio }
                val siguienteId = if (esHoy) clases.firstOrNull { LocalTime.parse(it.horaInicio) > ahora }?.id else null
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(clases, key = { it.id }) { clase ->
                        val estado = when {
                            !esHoy -> null
                            ahora >= LocalTime.parse(clase.horaInicio) && ahora < LocalTime.parse(clase.horaFin) -> EstadoClase.EN_CURSO
                            clase.id == siguienteId -> EstadoClase.SIGUIENTE
                            ahora >= LocalTime.parse(clase.horaFin) -> EstadoClase.TERMINO
                            else -> null
                        }
                        TarjetaClase(clase, estado, editable = uiState.esAdmin, onClick = { onEditar(clase.id) })
                    }
                }
            }
        }
    }
}

private enum class EstadoClase { EN_CURSO, SIGUIENTE, TERMINO }

@Composable
private fun FranjaSemana(uiState: HorarioUiState, onDia: (Int) -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DIAS_SEMANA.forEach { (dia, nombre) ->
                val fecha = fechaDe(dia)
                val seleccionado = uiState.diaSeleccionado == dia
                val esHoy = fecha == LocalDate.now()
                val fondo = if (seleccionado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                val texto = if (seleccionado) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .background(fondo, MaterialTheme.shapes.medium)
                        .then(
                            if (esHoy && !seleccionado) {
                                Modifier.border(2.dp, MaterialTheme.colorScheme.secondary, MaterialTheme.shapes.medium)
                            } else Modifier
                        )
                        .clickable { onDia(dia) }
                        .padding(vertical = 8.dp)
                ) {
                    Text(nombre.take(3), style = MaterialTheme.typography.labelMedium, color = texto)
                    Text(
                        "${fecha.dayOfMonth}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = texto
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.height(6.dp)) {
                        repeat(uiState.cantidadEn(dia).coerceAtMost(3)) {
                            Box(
                                Modifier.size(5.dp).background(
                                    if (seleccionado) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                    CircleShape
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaClase(clase: Horario, estado: EstadoClase?, editable: Boolean, onClick: () -> Unit) {
    val color = clase.color.aColor()
    val minutos = Duration.between(LocalTime.parse(clase.horaInicio), LocalTime.parse(clase.horaFin)).toMinutes()
    val textoDuracion = buildString {
        if (minutos / 60 > 0) append("${minutos / 60} h")
        if (minutos % 60 > 0) append(" ${minutos % 60} min")
    }.trim()
    Card(
        onClick = onClick,
        enabled = editable,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (estado == EstadoClase.EN_CURSO) 4.dp else 1.dp)
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(6.dp).fillMaxHeight().background(color))
            Column(Modifier.padding(14.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Schedule, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                    Text(
                        "  ${clase.horaInicio} – ${clase.horaFin}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "  ·  $textoDuracion",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    when (estado) {
                        EstadoClase.EN_CURSO -> Etiqueta("En curso", Exito, ExitoSuave)
                        EstadoClase.SIGUIENTE -> Etiqueta("Siguiente", Informacion, InformacionSuave)
                        EstadoClase.TERMINO -> Etiqueta(
                            "Terminó",
                            MaterialTheme.colorScheme.onSurfaceVariant,
                            MaterialTheme.colorScheme.surfaceVariant
                        )
                        null -> Unit
                    }
                }
                Text(clase.materiaNombre, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Detalle(Icons.Outlined.MeetingRoom, clase.salon)
                    Detalle(Icons.Outlined.Person, clase.docenteNombre ?: "Sin docente")
                }
            }
        }
    }
}

@Composable
private fun Detalle(icono: ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
        Text(texto, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
