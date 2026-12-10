package co.edu.iub.uninotes.domain.repository

import co.edu.iub.uninotes.domain.model.Sesion
import co.edu.iub.uninotes.domain.model.Usuario
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val sesion: StateFlow<Sesion?>
    suspend fun iniciarSesion(cedula: String, password: String): Usuario
    suspend fun cambiarPassword(actual: String, nueva: String): Usuario
    suspend fun obtenerPerfil(): Usuario
    fun cerrarSesion()
}
