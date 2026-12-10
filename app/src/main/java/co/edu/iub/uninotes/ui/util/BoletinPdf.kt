package co.edu.iub.uninotes.ui.util

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import co.edu.iub.uninotes.ui.state.calificaciones.Boletin
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val AZUL = 0xFF1B2A4A.toInt()
private const val AMARILLO = 0xFFFFC72C.toInt()
private const val GRIS = 0xFF64748B.toInt()

fun compartirBoletinPdf(context: Context, boletin: Boletin) {
    val documento = PdfDocument()
    val pagina = documento.startPage(PdfDocument.PageInfo.Builder(612, 792, 1).create())
    val lienzo = pagina.canvas
    val texto = Paint().apply { isAntiAlias = true; textSize = 11f; color = AZUL }
    val negrita = Paint(texto).apply { typeface = Typeface.DEFAULT_BOLD }

    lienzo.drawRect(0f, 0f, 612f, 90f, Paint().apply { color = AZUL })
    lienzo.drawText("UniNotes", 40f, 45f, Paint(negrita).apply { textSize = 24f; color = AMARILLO })
    lienzo.drawText("Boletín de calificaciones", 40f, 70f, Paint(texto).apply { textSize = 13f; color = 0xFFFFFFFF.toInt() })
    val fecha = LocalDate.now().format(DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-CO")))
    lienzo.drawText(fecha, 420f, 70f, Paint(texto).apply { color = 0xFFFFFFFF.toInt() })

    val e = boletin.estudiante
    var y = 125f
    lienzo.drawText(e.nombre, 40f, y, Paint(negrita).apply { textSize = 15f })
    y += 18f
    lienzo.drawText(listOfNotNull("C.C. ${e.cedula}", e.programa, e.semestre?.let { "Semestre $it" }).joinToString("  ·  "), 40f, y, Paint(texto).apply { color = GRIS })

    y += 35f
    val columnas = listOf(40f, 260f, 310f, 360f, 410f, 465f)
    lienzo.drawRect(35f, y - 15f, 577f, y + 7f, Paint().apply { color = 0xFFE2E8F0.toInt() })
    listOf("Módulo", "Créd.", "C1 30%", "C2 30%", "C3 40%", "Acumulado").forEachIndexed { i, titulo ->
        lienzo.drawText(titulo, columnas[i], y, negrita)
    }
    boletin.filas.forEach { fila ->
        y += 24f
        lienzo.drawText(fila.modulo.take(34), columnas[0], y, texto)
        lienzo.drawText("${fila.creditos}", columnas[1], y, texto)
        fila.cortes.take(3).forEachIndexed { i, nota -> lienzo.drawText(nota?.formatoNota() ?: "—", columnas[2 + i], y, texto) }
        lienzo.drawText("${fila.acumulado.formatoNota()}  ${fila.estado}", columnas[5], y, negrita)
        lienzo.drawLine(35f, y + 8f, 577f, y + 8f, Paint().apply { color = 0xFFE2E8F0.toInt() })
    }

    y += 45f
    lienzo.drawText("Promedio ponderado: ${boletin.promedio.formatoNota()}", 40f, y, Paint(negrita).apply { textSize = 15f })
    lienzo.drawText("Créditos matriculados: ${boletin.creditos}", 360f, y, negrita)
    lienzo.drawText("Documento informativo generado por UniNotes. No es un certificado oficial.", 40f, 760f, Paint(texto).apply { textSize = 9f; color = GRIS })

    documento.finishPage(pagina)

    val carpeta = File(context.cacheDir, "boletines").apply { mkdirs() }
    val archivo = File(carpeta, "boletin_${e.cedula}.pdf")
    archivo.outputStream().use { documento.writeTo(it) }
    documento.close()

    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
    val compartir = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "Boletín de notas - ${e.nombre}")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(compartir, "Compartir boletín"))
}
