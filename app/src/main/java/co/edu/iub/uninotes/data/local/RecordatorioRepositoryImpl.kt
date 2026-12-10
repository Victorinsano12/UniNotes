package co.edu.iub.uninotes.data.local

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import co.edu.iub.uninotes.domain.model.Actividad
import co.edu.iub.uninotes.domain.model.Horario
import co.edu.iub.uninotes.domain.repository.RecordatorioRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject

class RecordatorioRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : RecordatorioRepository {

    private val alarmas = context.getSystemService(AlarmManager::class.java)

    override fun programarActividades(actividades: List<Actividad>) {
        actividades.forEach { actividad ->
            programar(
                codigo = 100_000 + actividad.id,
                momento = actividad.fechaLimite.minusHours(24),
                titulo = "Mañana vence: ${actividad.titulo}",
                mensaje = "${actividad.tipo.etiqueta} de ${actividad.materiaNombre}"
            )
        }
    }

    override fun programarClases(clasesHoy: List<Horario>) {
        clasesHoy.forEach { clase ->
            val inicio = LocalDateTime.of(LocalDate.now(), LocalTime.parse(clase.horaInicio))
            programar(
                codigo = 200_000 + clase.id,
                momento = inicio.minusMinutes(15),
                titulo = "Tu clase empieza en 15 minutos",
                mensaje = "${clase.materiaNombre} · Salón ${clase.salon}"
            )
        }
    }

    private fun programar(codigo: Int, momento: LocalDateTime, titulo: String, mensaje: String) {
        if (momento.isBefore(LocalDateTime.now())) return
        val intent = Intent(context, RecordatorioReceiver::class.java)
            .putExtra(RecordatorioReceiver.TITULO, titulo)
            .putExtra(RecordatorioReceiver.MENSAJE, mensaje)
            .putExtra(RecordatorioReceiver.CODIGO, codigo)
        val pendiente = PendingIntent.getBroadcast(
            context, codigo, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val milis = momento.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        alarmas.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, milis, pendiente)
    }
}
