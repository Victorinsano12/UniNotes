package co.edu.iub.uninotes.data.repository

import co.edu.iub.uninotes.data.mapper.response.toDomain
import co.edu.iub.uninotes.data.remote.ProyeccionApi
import co.edu.iub.uninotes.data.remote.llamarApi
import co.edu.iub.uninotes.data.remote.request.MetaRequest
import co.edu.iub.uninotes.domain.model.Proyeccion
import co.edu.iub.uninotes.domain.repository.ProyeccionRepository
import javax.inject.Inject

class ProyeccionRepositoryImpl @Inject constructor(
    private val api: ProyeccionApi
) : ProyeccionRepository {

    override suspend fun resumen(): List<Proyeccion> = llamarApi { api.resumen().map { it.toDomain() } }

    override suspend fun detalle(materiaId: Int, meta: Double?): Proyeccion = llamarApi {
        api.detalle(materiaId, meta).toDomain()
    }

    override suspend fun guardarMeta(materiaId: Int, meta: Double): Proyeccion = llamarApi {
        api.guardarMeta(materiaId, MetaRequest(meta)).toDomain()
    }
}
