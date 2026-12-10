package co.edu.iub.uninotes.domain.repository

import co.edu.iub.uninotes.domain.model.Actividad
import co.edu.iub.uninotes.domain.model.ActividadInput
import co.edu.iub.uninotes.domain.model.EstadoActividad

interface ActividadRepository {
    suspend fun publicadas(materiaId: Int?): List<Actividad>
    suspend fun crear(actividad: ActividadInput): Actividad
    suspend fun actualizar(id: Int, actividad: ActividadInput): Actividad
    suspend fun eliminar(id: Int)

    suspend fun mias(estado: EstadoActividad?, materiaId: Int?): List<Actividad>
    suspend fun marcar(id: Int, completada: Boolean): Actividad
}
