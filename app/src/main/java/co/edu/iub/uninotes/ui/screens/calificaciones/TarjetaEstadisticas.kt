package co.edu.iub.uninotes.ui.screens.calificaciones

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import co.edu.iub.uninotes.ui.state.calificaciones.EstadisticasCurso
import co.edu.iub.uninotes.ui.theme.Exito
import co.edu.iub.uninotes.ui.util.formatoNota

private val COLORES_RANGOS = listOf(Color(0xFFDC2626), Color(0xFFF59E0B), Color(0xFF16A34A))

@Composable
fun TarjetaEstadisticas(estadisticas: EstadisticasCurso) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Resumen del curso", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

            Row(Modifier.fillMaxWidth()) {
                Dato(estadisticas.promedio.formatoNota(), "Promedio", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                Dato(estadisticas.mejor.formatoNota(), "Mejor", Exito, Modifier.weight(1f))
                Dato(estadisticas.peor.formatoNota(), "Más baja", MaterialTheme.colorScheme.error, Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth()) {
                Dato("${estadisticas.aprueban}", "Aprueban", Exito, Modifier.weight(1f))
                Dato("${estadisticas.reprueban}", "Reprueban", MaterialTheme.colorScheme.error, Modifier.weight(1f))
                Dato("${estadisticas.sinNotas}", "Sin notas", MaterialTheme.colorScheme.onSurfaceVariant, Modifier.weight(1f))
            }

            Text("Estudiantes por rango de nota", style = MaterialTheme.typography.labelLarge)
            GraficaBarras(estadisticas.rangos)
        }
    }
}

@Composable
private fun Dato(valor: String, etiqueta: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(valor, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
        Text(etiqueta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun GraficaBarras(rangos: List<Pair<String, Int>>) {
    val maximo = rangos.maxOf { it.second }.coerceAtLeast(1)
    var mostrar by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { mostrar = true }

    Row(
        Modifier.fillMaxWidth().height(140.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        rangos.forEachIndexed { i, (etiqueta, cantidad) ->
            val altura by animateFloatAsState(
                targetValue = if (mostrar) cantidad.toFloat() / maximo else 0f,
                animationSpec = tween(800, delayMillis = i * 150),
                label = "barra$i"
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxHeight()) {
                Text("$cantidad", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Box(Modifier.weight(1f).width(44.dp), contentAlignment = Alignment.BottomCenter) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(altura.coerceAtLeast(0.02f))
                            .background(COLORES_RANGOS[i], RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    )
                }
                Text(etiqueta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
