package co.edu.iub.uninotes.domain.repository

import co.edu.iub.uninotes.domain.model.Rol
import co.edu.iub.uninotes.domain.model.Usuario
import co.edu.iub.uninotes.domain.model.UsuarioInput

interface UsuarioRepository {
    suspend fun listar(rol: Rol?, busqueda: String?): List<Usuario>
    suspend fun obtener(id: Int): Usuario
    suspend fun crear(usuario: UsuarioInput): Usuario
    suspend fun actualizar(id: Int, usuario: UsuarioInput): Usuario
    suspend fun cambiarEstado(id: Int, activo: Boolean): Usuario
    suspend fun restablecerPassword(id: Int): Usuario
    suspend fun eliminar(id: Int)
}
