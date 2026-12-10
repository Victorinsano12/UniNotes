package co.edu.iub.uninotes.data.repository

import co.edu.iub.uninotes.data.mapper.request.toRequest
import co.edu.iub.uninotes.data.mapper.response.toDomain
import co.edu.iub.uninotes.data.remote.CalificacionApi
import co.edu.iub.uninotes.data.remote.llamarApi
import co.edu.iub.uninotes.data.remote.request.GuardarNotasCortesRequest
import co.edu.iub.uninotes.domain.model.DetalleCalificaciones
import co.edu.iub.uninotes.domain.model.NotasCortesInput
import co.edu.iub.uninotes.domain.model.PlanillaCortes
import co.edu.iub.uninotes.domain.model.ResumenCalificaciones
import co.edu.iub.uninotes.domain.repository.CalificacionRepository
import javax.inject.Inject

class CalificacionRepositoryImpl @Inject constructor(
    private val api: CalificacionApi
) : CalificacionRepository {

    override suspend fun planilla(materiaId: Int): PlanillaCortes = llamarApi {
        api.planilla(materiaId).toDomain()
    }

    override suspend fun guardarNotas(materiaId: Int, notas: List<NotasCortesInput>): PlanillaCortes = llamarApi {
        api.guardarNotas(materiaId, GuardarNotasCortesRequest(notas.map { it.toRequest() })).toDomain()
    }

    override suspend fun resumen(): ResumenCalificaciones = llamarApi { api.resumen().toDomain() }

    override suspend fun detalle(materiaId: Int): DetalleCalificaciones = llamarApi {
        api.detalle(materiaId).toDomain()
    }
}
