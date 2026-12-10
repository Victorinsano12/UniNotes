package co.edu.iub.uninotes.data.repository

import co.edu.iub.uninotes.data.mapper.request.toRequest
import co.edu.iub.uninotes.data.mapper.response.toDomain
import co.edu.iub.uninotes.data.remote.MateriaApi
import co.edu.iub.uninotes.data.remote.llamarApi
import co.edu.iub.uninotes.data.remote.request.AsignarDocenteRequest
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.domain.model.MateriaInput
import co.edu.iub.uninotes.domain.repository.MateriaRepository
import javax.inject.Inject

class MateriaRepositoryImpl @Inject constructor(
    private val api: MateriaApi
) : MateriaRepository {

    override suspend fun listar(busqueda: String?): List<Materia> = llamarApi {
        api.listar(busqueda?.ifBlank { null }).map { it.toDomain() }
    }

    override suspend fun misMaterias(): List<Materia> = llamarApi { api.misMaterias().map { it.toDomain() } }

    override suspend fun programas(): List<String> = llamarApi { api.programas() }

    override suspend fun obtener(id: Int): Materia = llamarApi { api.obtener(id).toDomain() }

    override suspend fun crear(materia: MateriaInput): Materia = llamarApi {
        api.crear(materia.toRequest()).toDomain()
    }

    override suspend fun actualizar(id: Int, materia: MateriaInput): Materia = llamarApi {
        api.actualizar(id, materia.toRequest()).toDomain()
    }

    override suspend fun asignarDocente(id: Int, docenteId: Int?): Materia = llamarApi {
        api.asignarDocente(id, AsignarDocenteRequest(docenteId)).toDomain()
    }

    override suspend fun eliminar(id: Int) = llamarApi { api.eliminar(id) }
}
