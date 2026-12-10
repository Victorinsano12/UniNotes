package co.edu.iub.uninotes.data.repository

import co.edu.iub.uninotes.data.local.ImagenCompresor
import co.edu.iub.uninotes.data.mapper.request.toRequest
import co.edu.iub.uninotes.data.mapper.response.toDomain
import co.edu.iub.uninotes.data.remote.ApunteApi
import co.edu.iub.uninotes.data.remote.llamarApi
import co.edu.iub.uninotes.domain.model.AppException
import co.edu.iub.uninotes.domain.model.Apunte
import co.edu.iub.uninotes.domain.model.ApunteInput
import co.edu.iub.uninotes.domain.repository.ApunteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

class ApunteRepositoryImpl @Inject constructor(
    private val api: ApunteApi,
    private val compresor: ImagenCompresor
) : ApunteRepository {

    override suspend fun listar(materiaId: Int?, busqueda: String?): List<Apunte> = llamarApi {
        api.listar(materiaId, busqueda?.ifBlank { null }).map { it.toDomain() }
    }

    override suspend fun obtener(id: Int): Apunte = llamarApi { api.obtener(id).toDomain() }

    override suspend fun crear(apunte: ApunteInput): Apunte = llamarApi {
        api.crear(apunte.toRequest()).toDomain()
    }

    override suspend fun actualizar(id: Int, apunte: ApunteInput): Apunte = llamarApi {
        api.actualizar(id, apunte.toRequest()).toDomain()
    }

    override suspend fun eliminar(id: Int) = llamarApi { api.eliminar(id) }

    override suspend fun agregarFoto(apunteId: Int, uri: String): Apunte {
        val bytes = withContext(Dispatchers.IO) {
            runCatching { compresor.comprimir(uri) }.getOrElse {
                throw AppException("No se pudo leer la imagen seleccionada")
            }
        }
        val cuerpo = bytes.toRequestBody("image/jpeg".toMediaType())
        val parte = MultipartBody.Part.createFormData("foto", "apunte.jpg", cuerpo)
        return llamarApi { api.agregarFoto(apunteId, parte).toDomain() }
    }

    override suspend fun eliminarFoto(fotoId: Int): Apunte = llamarApi { api.eliminarFoto(fotoId).toDomain() }
}
