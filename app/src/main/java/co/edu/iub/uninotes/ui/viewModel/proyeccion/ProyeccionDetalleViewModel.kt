package co.edu.iub.uninotes.ui.viewModel.proyeccion

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.model.Proyeccion
import co.edu.iub.uninotes.domain.usecase.proyeccion.CalcularProyeccionUseCase
import co.edu.iub.uninotes.domain.usecase.proyeccion.GuardarMetaUseCase
import co.edu.iub.uninotes.ui.state.UiEvent
import co.edu.iub.uninotes.ui.state.proyeccion.ProyeccionDetalleUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject

@HiltViewModel
class ProyeccionDetalleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val calcularProyeccion: CalcularProyeccionUseCase,
    private val guardarMeta: GuardarMetaUseCase
) : ViewModel() {

    private val materiaId: Int = checkNotNull(savedStateHandle["materiaId"])

    private val _uiState = MutableStateFlow(ProyeccionDetalleUiState())
    val uiState = _uiState.asStateFlow()

    private val _eventos = MutableSharedFlow<UiEvent>()
    val eventos = _eventos.asSharedFlow()

    private var simulacion: Job? = null

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                mostrar(calcularProyeccion(materiaId))
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudo calcular la proyección") }
            }
        }
    }

    private fun mostrar(p: Proyeccion) =
        _uiState.update { it.copy(proyeccion = p, meta = p.meta.toFloat(), cargando = false, calculando = false) }

    fun onMeta(valor: Float) {
        val meta = redondear(valor)
        _uiState.update { it.copy(meta = meta.toFloat()) }
        simulacion?.cancel()
        simulacion = viewModelScope.launch {
            delay(300)
            _uiState.update { it.copy(calculando = true) }
            try {
                val p = calcularProyeccion(materiaId, meta)
                _uiState.update { it.copy(proyeccion = p, calculando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(calculando = false) }
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudo simular la meta"))
            }
        }
    }

    fun guardar() {
        val meta = redondear(_uiState.value.meta)
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            try {
                mostrar(guardarMeta(materiaId, meta))
                _eventos.emit(UiEvent.Mensaje("Meta guardada"))
            } catch (e: Exception) {
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudo guardar la meta"))
            } finally {
                _uiState.update { it.copy(guardando = false) }
            }
        }
    }

    private fun redondear(valor: Float): Double =
        BigDecimal(valor.toDouble()).setScale(1, RoundingMode.HALF_UP).toDouble()
}
