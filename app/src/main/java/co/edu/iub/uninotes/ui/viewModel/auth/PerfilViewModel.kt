package co.edu.iub.uninotes.ui.viewModel.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.usecase.auth.CerrarSesionUseCase
import co.edu.iub.uninotes.domain.usecase.auth.ObtenerPerfilUseCase
import co.edu.iub.uninotes.domain.usecase.auth.ObtenerSesionUseCase
import co.edu.iub.uninotes.ui.state.UiEvent
import co.edu.iub.uninotes.ui.state.auth.PerfilUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PerfilViewModel @Inject constructor(
    obtenerSesion: ObtenerSesionUseCase,
    private val obtenerPerfil: ObtenerPerfilUseCase,
    private val cerrarSesion: CerrarSesionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PerfilUiState(usuario = obtenerSesion().value?.usuario))
    val uiState = _uiState.asStateFlow()

    private val _eventos = MutableSharedFlow<UiEvent>()
    val eventos = _eventos.asSharedFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            try {
                val usuario = obtenerPerfil()
                _uiState.update { it.copy(usuario = usuario, cargando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false) }
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudo actualizar el perfil"))
            }
        }
    }

    fun salir() = cerrarSesion()
}
