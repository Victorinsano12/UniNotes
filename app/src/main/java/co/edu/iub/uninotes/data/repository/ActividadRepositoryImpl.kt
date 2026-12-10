package co.edu.iub.uninotes.data.repository

import co.edu.iub.uninotes.data.mapper.request.toRequest
import co.edu.iub.uninotes.data.mapper.response.toDomain
import co.edu.iub.uninotes.data.remote.ActividadApi
import co.edu.iub.uninotes.data.remote.llamarApi
import co.edu.iub.uninotes.domain.model.Actividad
import co.edu.iub.uninotes.domain.model.ActividadInput
import co.edu.iub.uninotes.domain.model.EstadoActividad
import co.edu.iub.uninotes.domain.repository.ActividadRepository
import javax.inject.Inject

class ActividadRepositoryImpl @Inject constructor(
    private val api: ActividadApi
) : ActividadRepository {

    override suspend fun publicadas(materiaId: Int?): List<Actividad> = llamarApi {
        api.publicadas(materiaId).map { it.toDomain() }
    }

    override suspend fun crear(actividad: ActividadInput): Actividad = llamarApi {
        api.crear(actividad.toRequest()).toDomain()
    }

    override suspend fun actualizar(id: Int, actividad: ActividadInput): Actividad = llamarApi {
        api.actualizar(id, actividad.toRequest()).toDomain()
    }

    override suspend fun eliminar(id: Int) = llamarApi { api.eliminar(id) }

    override suspend fun mias(estado: EstadoActividad?, materiaId: Int?): List<Actividad> = llamarApi {
        api.mias(estado?.name, materiaId).map { it.toDomain() }
    }

    override suspend fun marcar(id: Int, completada: Boolean): Actividad = llamarApi {
        (if (completada) api.completar(id) else api.desmarcar(id)).toDomain()
    }
}
