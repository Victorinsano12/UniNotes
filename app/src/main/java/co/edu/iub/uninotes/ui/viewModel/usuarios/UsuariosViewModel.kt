package co.edu.iub.uninotes.ui.viewModel.usuarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.model.Rol
import co.edu.iub.uninotes.domain.model.Usuario
import co.edu.iub.uninotes.domain.usecase.usuarios.CambiarEstadoUsuarioUseCase
import co.edu.iub.uninotes.domain.usecase.usuarios.EliminarUsuarioUseCase
import co.edu.iub.uninotes.domain.usecase.usuarios.ListarUsuariosUseCase
import co.edu.iub.uninotes.domain.usecase.usuarios.RestablecerPasswordUseCase
import co.edu.iub.uninotes.ui.state.UiEvent
import co.edu.iub.uninotes.ui.state.usuarios.UsuariosUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UsuariosViewModel @Inject constructor(
    private val listarUsuarios: ListarUsuariosUseCase,
    private val cambiarEstado: CambiarEstadoUsuarioUseCase,
    private val restablecerPassword: RestablecerPasswordUseCase,
    private val eliminarUsuario: EliminarUsuarioUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(UsuariosUiState())
    val uiState = _uiState.asStateFlow()

    private val _eventos = MutableSharedFlow<UiEvent>()
    val eventos = _eventos.asSharedFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val usuarios = listarUsuarios(rol = _uiState.value.filtroRol)
                _uiState.update { it.copy(usuarios = usuarios, cargando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudieron cargar los usuarios") }
            }
        }
    }

    fun onFiltroRol(rol: Rol?) {
        _uiState.update { it.copy(filtroRol = rol) }
        cargar()
    }

    fun onBusqueda(texto: String) = _uiState.update { it.copy(busqueda = texto) }

    fun alternarEstado(usuario: Usuario) = ejecutar(
        if (usuario.activo) "Usuario desactivado" else "Usuario activado"
    ) { cambiarEstado(usuario.id, !usuario.activo) }

    fun restablecer(usuario: Usuario) = ejecutar(
        "La contraseña de ${usuario.nombre} volvió a ser su cédula"
    ) { restablecerPassword(usuario.id) }

    fun eliminar(usuario: Usuario) = ejecutar("Usuario eliminado") { eliminarUsuario(usuario.id) }

    private fun ejecutar(mensajeExito: String, accion: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                accion()
                _eventos.emit(UiEvent.Mensaje(mensajeExito))
                cargar()
            } catch (e: Exception) {
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudo completar la acción"))
            }
        }
    }
}
