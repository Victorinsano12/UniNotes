package co.edu.iub.uninotes.ui.viewModel.apuntes

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.model.Foto
import co.edu.iub.uninotes.domain.usecase.apuntes.AgregarFotoUseCase
import co.edu.iub.uninotes.domain.usecase.apuntes.EliminarApunteUseCase
import co.edu.iub.uninotes.domain.usecase.apuntes.EliminarFotoUseCase
import co.edu.iub.uninotes.domain.usecase.apuntes.ObtenerApunteUseCase
import co.edu.iub.uninotes.ui.state.UiEvent
import co.edu.iub.uninotes.ui.state.apuntes.ApunteDetalleUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ApunteDetalleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val obtenerApunte: ObtenerApunteUseCase,
    private val eliminarApunte: EliminarApunteUseCase,
    private val agregarFoto: AgregarFotoUseCase,
    private val eliminarFoto: EliminarFotoUseCase
) : ViewModel() {

    val apunteId: Int = checkNotNull(savedStateHandle["id"])

    private val _uiState = MutableStateFlow(ApunteDetalleUiState())
    val uiState = _uiState.asStateFlow()

    private val _eventos = MutableSharedFlow<UiEvent>()
    val eventos = _eventos.asSharedFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                _uiState.update { it.copy(apunte = obtenerApunte(apunteId), cargando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudo cargar el apunte") }
            }
        }
    }

    fun subirFoto(uri: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(subiendoFoto = true) }
            try {
                _uiState.update { it.copy(apunte = agregarFoto(apunteId, uri)) }
                _eventos.emit(UiEvent.Mensaje("Foto agregada"))
            } catch (e: Exception) {
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudo subir la foto"))
            } finally {
                _uiState.update { it.copy(subiendoFoto = false) }
            }
        }
    }

    fun quitarFoto(foto: Foto) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(apunte = eliminarFoto(foto.id)) }
                _eventos.emit(UiEvent.Mensaje("Foto eliminada"))
            } catch (e: Exception) {
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudo eliminar la foto"))
            }
        }
    }

    fun eliminar() {
        viewModelScope.launch {
            try {
                eliminarApunte(apunteId)
                _eventos.emit(UiEvent.Guardado)
            } catch (e: Exception) {
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudo eliminar el apunte"))
            }
        }
    }
}

@HiltViewModel
class FotoVisorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val obtenerApunte: ObtenerApunteUseCase
) : ViewModel() {

    private val apunteId: Int = checkNotNull(savedStateHandle["apunteId"])
    val indiceInicial: Int = savedStateHandle["indice"] ?: 0

    private val _fotos = MutableStateFlow<List<Foto>>(emptyList())
    val fotos = _fotos.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching { obtenerApunte(apunteId) }.onSuccess { _fotos.value = it.fotos }
        }
    }
}
