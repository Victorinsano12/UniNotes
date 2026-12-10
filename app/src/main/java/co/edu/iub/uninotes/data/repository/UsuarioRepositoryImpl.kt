package co.edu.iub.uninotes.data.repository

import co.edu.iub.uninotes.data.mapper.request.toRequest
import co.edu.iub.uninotes.data.mapper.response.toDomain
import co.edu.iub.uninotes.data.remote.UsuarioApi
import co.edu.iub.uninotes.data.remote.llamarApi
import co.edu.iub.uninotes.data.remote.request.EstadoUsuarioRequest
import co.edu.iub.uninotes.domain.model.Rol
import co.edu.iub.uninotes.domain.model.Usuario
import co.edu.iub.uninotes.domain.model.UsuarioInput
import co.edu.iub.uninotes.domain.repository.UsuarioRepository
import javax.inject.Inject

class UsuarioRepositoryImpl @Inject constructor(
    private val api: UsuarioApi
) : UsuarioRepository {

    override suspend fun listar(rol: Rol?, busqueda: String?): List<Usuario> = llamarApi {
        api.listar(rol?.name, busqueda?.ifBlank { null }).map { it.toDomain() }
    }

    override suspend fun obtener(id: Int): Usuario = llamarApi { api.obtener(id).toDomain() }

    override suspend fun crear(usuario: UsuarioInput): Usuario = llamarApi {
        api.crear(usuario.toRequest()).toDomain()
    }

    override suspend fun actualizar(id: Int, usuario: UsuarioInput): Usuario = llamarApi {
        api.actualizar(id, usuario.toRequest()).toDomain()
    }

    override suspend fun cambiarEstado(id: Int, activo: Boolean): Usuario = llamarApi {
        api.cambiarEstado(id, EstadoUsuarioRequest(activo)).toDomain()
    }

    override suspend fun restablecerPassword(id: Int): Usuario = llamarApi {
        api.restablecerPassword(id).toDomain()
    }

    override suspend fun eliminar(id: Int) = llamarApi { api.eliminar(id) }
}
