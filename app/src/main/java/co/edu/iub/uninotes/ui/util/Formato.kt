package co.edu.iub.uninotes.ui.util

import androidx.compose.ui.graphics.Color
import co.edu.iub.uninotes.ui.theme.AzulIub
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val espanol = Locale.forLanguageTag("es-CO")
private val formatoFechaHora = DateTimeFormatter.ofPattern("EEE d MMM · h:mm a", espanol)
private val formatoFecha = DateTimeFormatter.ofPattern("d MMM yyyy", espanol)

fun String.aColor(): Color =
    runCatching { Color(android.graphics.Color.parseColor(this)) }.getOrDefault(AzulIub)

fun Double.formatoNota(): String = String.format(Locale.US, "%.2f", this)

fun Double.formatoPorcentaje(): String =
    if (this % 1.0 == 0.0) "${this.toInt()} %" else String.format(Locale.US, "%.1f %%", this)

fun LocalDateTime.formatoFechaHora(): String = format(formatoFechaHora).replaceFirstChar { it.uppercase() }

fun LocalDate.formatoFecha(): String = format(formatoFecha)

fun String.aNumero(): Double? = trim().replace(',', '.').toDoubleOrNull()

fun String.iniciales(): String =
    split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }

fun String.sinTildes(): String =
    java.text.Normalizer.normalize(this, java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .lowercase()
        .trim()

fun String.coincideCon(busqueda: String): Boolean = sinTildes().contains(busqueda.sinTildes())
