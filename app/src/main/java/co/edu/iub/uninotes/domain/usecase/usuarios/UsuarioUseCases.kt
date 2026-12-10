package co.edu.iub.uninotes.domain.usecase.usuarios

import co.edu.iub.uninotes.domain.model.Rol
import co.edu.iub.uninotes.domain.model.UsuarioInput
import co.edu.iub.uninotes.domain.repository.UsuarioRepository
import javax.inject.Inject

class ListarUsuariosUseCase @Inject constructor(private val repository: UsuarioRepository) {
    suspend operator fun invoke(rol: Rol? = null, busqueda: String? = null) = repository.listar(rol, busqueda)
}

class ObtenerUsuarioUseCase @Inject constructor(private val repository: UsuarioRepository) {
    suspend operator fun invoke(id: Int) = repository.obtener(id)
}

class CrearUsuarioUseCase @Inject constructor(private val repository: UsuarioRepository) {
    suspend operator fun invoke(usuario: UsuarioInput) = repository.crear(usuario)
}

class ActualizarUsuarioUseCase @Inject constructor(private val repository: UsuarioRepository) {
    suspend operator fun invoke(id: Int, usuario: UsuarioInput) = repository.actualizar(id, usuario)
}

class CambiarEstadoUsuarioUseCase @Inject constructor(private val repository: UsuarioRepository) {
    suspend operator fun invoke(id: Int, activo: Boolean) = repository.cambiarEstado(id, activo)
}

class RestablecerPasswordUseCase @Inject constructor(private val repository: UsuarioRepository) {
    suspend operator fun invoke(id: Int) = repository.restablecerPassword(id)
}

class EliminarUsuarioUseCase @Inject constructor(private val repository: UsuarioRepository) {
    suspend operator fun invoke(id: Int) = repository.eliminar(id)
}
