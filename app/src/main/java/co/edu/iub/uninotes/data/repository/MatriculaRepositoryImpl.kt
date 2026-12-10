package co.edu.iub.uninotes.data.repository

import co.edu.iub.uninotes.data.mapper.response.toDomain
import co.edu.iub.uninotes.data.remote.MatriculaApi
import co.edu.iub.uninotes.data.remote.llamarApi
import co.edu.iub.uninotes.data.remote.request.MatriculaRequest
import co.edu.iub.uninotes.domain.model.MatriculasEstudiante
import co.edu.iub.uninotes.domain.repository.MatriculaRepository
import javax.inject.Inject

class MatriculaRepositoryImpl @Inject constructor(
    private val api: MatriculaApi
) : MatriculaRepository {

    override suspend fun consultar(cedula: String): MatriculasEstudiante = llamarApi {
        api.consultar(cedula).toDomain()
    }

    override suspend fun matricular(cedula: String, materiaId: Int): MatriculasEstudiante = llamarApi {
        api.matricular(MatriculaRequest(cedula, materiaId)).toDomain()
    }

    override suspend fun retirar(matriculaId: Int) = llamarApi { api.retirar(matriculaId) }
}
