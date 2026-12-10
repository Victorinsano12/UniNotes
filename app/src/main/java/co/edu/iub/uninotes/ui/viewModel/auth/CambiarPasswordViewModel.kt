package co.edu.iub.uninotes.ui.viewModel.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.usecase.auth.CambiarPasswordUseCase
import co.edu.iub.uninotes.domain.usecase.auth.CerrarSesionUseCase
import co.edu.iub.uninotes.ui.state.UiEvent
import co.edu.iub.uninotes.ui.state.auth.CambiarPasswordUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CambiarPasswordViewModel @Inject constructor(
    private val cambiarPassword: CambiarPasswordUseCase,
    private val cerrarSesion: CerrarSesionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CambiarPasswordUiState())
    val uiState = _uiState.asStateFlow()

    private val _eventos = MutableSharedFlow<UiEvent>()
    val eventos = _eventos.asSharedFlow()

    fun onActualChange(valor: String) = _uiState.update { it.copy(actual = valor, errorActual = null) }
    fun onNuevaChange(valor: String) = _uiState.update { it.copy(nueva = valor, errorNueva = null) }
    fun onConfirmarChange(valor: String) = _uiState.update { it.copy(confirmar = valor, errorConfirmar = null) }

    fun guardar() {
        val estado = _uiState.value
        val errorActual = if (estado.actual.isBlank()) "Escribe tu contraseña actual" else null
        val errorNueva = if (!estado.esSegura) "La contraseña no cumple todos los requisitos" else null
        val errorConfirmar = if (!estado.coinciden) "Las contraseñas no coinciden" else null
        if (errorActual != null || errorNueva != null || errorConfirmar != null) {
            _uiState.update {
                it.copy(errorActual = errorActual, errorNueva = errorNueva, errorConfirmar = errorConfirmar)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            try {
                cambiarPassword(estado.actual, estado.nueva)
                _uiState.update { it.copy(guardando = false) }
                _eventos.emit(UiEvent.Guardado)
            } catch (e: Exception) {
                _uiState.update { it.copy(guardando = false) }
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudo cambiar la contraseña"))
            }
        }
    }

    fun salir() = cerrarSesion()
}
