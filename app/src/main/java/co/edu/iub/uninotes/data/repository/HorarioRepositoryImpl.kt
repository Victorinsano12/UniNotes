package co.edu.iub.uninotes.data.repository

import co.edu.iub.uninotes.data.mapper.request.toRequest
import co.edu.iub.uninotes.data.mapper.response.toDomain
import co.edu.iub.uninotes.data.remote.HorarioApi
import co.edu.iub.uninotes.data.remote.llamarApi
import co.edu.iub.uninotes.domain.model.Horario
import co.edu.iub.uninotes.domain.model.HorarioInput
import co.edu.iub.uninotes.domain.repository.HorarioRepository
import javax.inject.Inject

class HorarioRepositoryImpl @Inject constructor(
    private val api: HorarioApi
) : HorarioRepository {

    override suspend fun listar(materiaId: Int?): List<Horario> = llamarApi {
        api.listar(materiaId).map { it.toDomain() }
    }

    override suspend fun miHorario(): List<Horario> = llamarApi { api.miHorario().map { it.toDomain() } }

    override suspend fun crear(horario: HorarioInput): Horario = llamarApi {
        api.crear(horario.toRequest()).toDomain()
    }

    override suspend fun actualizar(id: Int, horario: HorarioInput): Horario = llamarApi {
        api.actualizar(id, horario.toRequest()).toDomain()
    }

    override suspend fun eliminar(id: Int) = llamarApi { api.eliminar(id) }
}
