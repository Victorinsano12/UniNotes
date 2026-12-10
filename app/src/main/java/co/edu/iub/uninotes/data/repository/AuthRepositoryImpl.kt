package co.edu.iub.uninotes.data.repository

import co.edu.iub.uninotes.data.local.SessionManager
import co.edu.iub.uninotes.data.mapper.response.toDomain
import co.edu.iub.uninotes.data.remote.AuthApi
import co.edu.iub.uninotes.data.remote.llamarApi
import co.edu.iub.uninotes.data.remote.request.CambioPasswordRequest
import co.edu.iub.uninotes.data.remote.request.LoginRequest
import co.edu.iub.uninotes.domain.model.Sesion
import co.edu.iub.uninotes.domain.model.Usuario
import co.edu.iub.uninotes.domain.repository.AuthRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val sessionManager: SessionManager
) : AuthRepository {

    override val sesion: StateFlow<Sesion?> = sessionManager.sesion

    override suspend fun iniciarSesion(cedula: String, password: String): Usuario = llamarApi {
        val respuesta = api.login(LoginRequest(cedula, password))
        val usuario = respuesta.usuario.toDomain()
        sessionManager.guardar(Sesion(respuesta.token, usuario))
        usuario
    }

    override suspend fun cambiarPassword(actual: String, nueva: String): Usuario = llamarApi {
        val usuario = api.cambiarPassword(CambioPasswordRequest(actual, nueva)).toDomain()
        sessionManager.actualizarUsuario(usuario)
        usuario
    }

    override suspend fun obtenerPerfil(): Usuario = llamarApi {
        val usuario = api.perfil().toDomain()
        sessionManager.actualizarUsuario(usuario)
        usuario
    }

    override fun cerrarSesion() = sessionManager.cerrar()
}
