package co.edu.iub.uninotes.domain.repository

import co.edu.iub.uninotes.domain.model.Actividad
import co.edu.iub.uninotes.domain.model.Horario

interface RecordatorioRepository {
    fun programarActividades(actividades: List<Actividad>)

    fun programarClases(clasesHoy: List<Horario>)
}
