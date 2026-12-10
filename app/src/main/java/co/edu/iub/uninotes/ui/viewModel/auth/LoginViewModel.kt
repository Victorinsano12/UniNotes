package co.edu.iub.uninotes.ui.viewModel.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.usecase.auth.IniciarSesionUseCase
import co.edu.iub.uninotes.ui.state.UiEvent
import co.edu.iub.uninotes.ui.state.auth.LoginUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val iniciarSesion: IniciarSesionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    private val _eventos = MutableSharedFlow<UiEvent>()
    val eventos = _eventos.asSharedFlow()

    fun onCedulaChange(valor: String) {
        _uiState.update { it.copy(cedula = valor.filter(Char::isDigit), errorCedula = null) }
    }

    fun onPasswordChange(valor: String) {
        _uiState.update { it.copy(password = valor, errorPassword = null) }
    }

    fun ingresar() {
        val estado = _uiState.value
        val errorCedula = if (estado.cedula.isBlank()) "Escribe tu número de cédula" else null
        val errorPassword = if (estado.password.isBlank()) "Escribe tu contraseña" else null
        if (errorCedula != null || errorPassword != null) {
            _uiState.update { it.copy(errorCedula = errorCedula, errorPassword = errorPassword) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            try {
                val usuario = iniciarSesion(estado.cedula, estado.password)
                _uiState.update { it.copy(cargando = false, primerIngreso = usuario.debeCambiarPassword) }
                _eventos.emit(UiEvent.Guardado)
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false) }
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudo iniciar sesión"))
            }
        }
    }
}
