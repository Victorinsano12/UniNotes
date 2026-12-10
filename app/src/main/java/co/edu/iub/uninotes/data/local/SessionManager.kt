package co.edu.iub.uninotes.data.local

import android.content.Context
import androidx.core.content.edit
import co.edu.iub.uninotes.domain.model.Sesion
import co.edu.iub.uninotes.domain.model.Usuario
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext context: Context,
    private val gson: Gson
) {
    private val prefs = context.getSharedPreferences("uninotes_sesion", Context.MODE_PRIVATE)

    private val _sesion = MutableStateFlow(leer())
    val sesion: StateFlow<Sesion?> = _sesion.asStateFlow()

    val token: String? get() = _sesion.value?.token

    fun guardar(sesion: Sesion) {
        prefs.edit {
            putString(CLAVE_TOKEN, sesion.token)
            putString(CLAVE_USUARIO, gson.toJson(sesion.usuario))
        }
        _sesion.value = sesion
    }

    fun actualizarUsuario(usuario: Usuario) {
        val actual = _sesion.value ?: return
        guardar(actual.copy(usuario = usuario))
    }

    fun cerrar() {
        prefs.edit { clear() }
        _sesion.value = null
    }

    private fun leer(): Sesion? {
        val token = prefs.getString(CLAVE_TOKEN, null) ?: return null
        val usuarioJson = prefs.getString(CLAVE_USUARIO, null) ?: return null
        return runCatching { Sesion(token, gson.fromJson(usuarioJson, Usuario::class.java)) }.getOrNull()
    }

    private companion object {
        const val CLAVE_TOKEN = "token"
        const val CLAVE_USUARIO = "usuario"
    }
}
