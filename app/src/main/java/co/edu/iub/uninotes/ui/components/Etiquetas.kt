package co.edu.iub.uninotes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import co.edu.iub.uninotes.domain.model.EstadoActividad
import co.edu.iub.uninotes.domain.model.EstadoMateria
import co.edu.iub.uninotes.domain.model.EstadoProyeccion
import co.edu.iub.uninotes.ui.theme.Advertencia
import co.edu.iub.uninotes.ui.theme.AdvertenciaSuave
import co.edu.iub.uninotes.ui.theme.Exito
import co.edu.iub.uninotes.ui.theme.ExitoSuave
import co.edu.iub.uninotes.ui.theme.Informacion
import co.edu.iub.uninotes.ui.theme.InformacionSuave
import co.edu.iub.uninotes.ui.theme.Peligro
import co.edu.iub.uninotes.ui.theme.PeligroSuave
import co.edu.iub.uninotes.ui.util.formatoNota

@Composable
fun Etiqueta(texto: String, colorTexto: Color, colorFondo: Color, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        color = colorTexto,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .background(colorFondo, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

@Composable
fun EtiquetaEstadoMateria(estado: EstadoMateria) = when (estado) {
    EstadoMateria.APROBADA -> Etiqueta(estado.etiqueta, Exito, ExitoSuave)
    EstadoMateria.REPROBADA -> Etiqueta(estado.etiqueta, Peligro, PeligroSuave)
    EstadoMateria.EN_CURSO -> Etiqueta(estado.etiqueta, Informacion, InformacionSuave)
}

@Composable
fun EtiquetaEstadoActividad(estado: EstadoActividad) = when (estado) {
    EstadoActividad.COMPLETADA -> Etiqueta(estado.etiqueta, Exito, ExitoSuave)
    EstadoActividad.VENCIDA -> Etiqueta(estado.etiqueta, Peligro, PeligroSuave)
    EstadoActividad.PENDIENTE -> Etiqueta(estado.etiqueta, Advertencia, AdvertenciaSuave)
}

@Composable
fun EtiquetaEstadoProyeccion(estado: EstadoProyeccion) = when (estado) {
    EstadoProyeccion.ALCANZABLE -> Etiqueta(estado.etiqueta, Advertencia, AdvertenciaSuave)
    EstadoProyeccion.ASEGURADA -> Etiqueta(estado.etiqueta, Exito, ExitoSuave)
    EstadoProyeccion.INALCANZABLE -> Etiqueta(estado.etiqueta, Peligro, PeligroSuave)
    EstadoProyeccion.DEFINITIVA -> Etiqueta(estado.etiqueta, Informacion, InformacionSuave)
}

@Composable
fun NotaCirculo(nota: Double?, notaMinima: Double = 3.0, tamano: Dp = 52.dp) {
    val (colorTexto, colorFondo) = when {
        nota == null -> MaterialTheme.colorScheme.onSurfaceVariant to MaterialTheme.colorScheme.surfaceVariant
        nota >= notaMinima -> Exito to ExitoSuave
        else -> Peligro to PeligroSuave
    }
    Box(
        modifier = Modifier.size(tamano).background(colorFondo, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            nota?.formatoNota() ?: "—",
            color = colorTexto,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PuntoColor(color: Color, tamano: Dp = 12.dp) {
    Box(Modifier.size(tamano).background(color, CircleShape))
}
