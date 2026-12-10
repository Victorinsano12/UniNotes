package co.edu.iub.uninotes.ui.viewModel.calificaciones

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.model.NotasCortesInput
import co.edu.iub.uninotes.domain.model.PORCENTAJES_CORTES
import co.edu.iub.uninotes.domain.model.PlanillaCortes
import co.edu.iub.uninotes.domain.usecase.calificaciones.GuardarNotasUseCase
import co.edu.iub.uninotes.domain.usecase.calificaciones.ObtenerPlanillaUseCase
import co.edu.iub.uninotes.ui.state.UiEvent
import co.edu.iub.uninotes.ui.state.calificaciones.CamposCortes
import co.edu.iub.uninotes.ui.state.calificaciones.PlanillaUiState
import co.edu.iub.uninotes.ui.util.aNumero
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlanillaViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val obtenerPlanilla: ObtenerPlanillaUseCase,
    private val guardarNotas: GuardarNotasUseCase
) : ViewModel() {

    private val materiaId: Int = checkNotNull(savedStateHandle["materiaId"])

    private val _uiState = MutableStateFlow(PlanillaUiState())
    val uiState = _uiState.asStateFlow()

    private val _eventos = MutableSharedFlow<UiEvent>()
    val eventos = _eventos.asSharedFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                mostrar(obtenerPlanilla(materiaId))
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudo cargar la planilla") }
            }
        }
    }

    private fun mostrar(planilla: PlanillaCortes) {
        fun texto(valor: Double?) = valor?.toString() ?: ""
        _uiState.update {
            it.copy(
                planilla = planilla,
                campos = planilla.estudiantes.associate { e ->
                    e.estudianteId to CamposCortes(texto(e.corte1), texto(e.corte2), texto(e.corte3))
                },
                errores = emptyMap(),
                cargando = false
            )
        }
    }

    fun onBusqueda(texto: String) = _uiState.update { it.copy(busqueda = texto) }

    fun onNota(estudianteId: Int, corte: Int, texto: String) = _uiState.update {
        val actual = it.campos[estudianteId] ?: CamposCortes()
        val valor = texto.take(4)
        val nuevo = when (corte) {
            0 -> actual.copy(corte1 = valor)
            1 -> actual.copy(corte2 = valor)
            else -> actual.copy(corte3 = valor)
        }
        val errores = (it.errores[estudianteId] ?: emptySet()) - corte
        it.copy(campos = it.campos + (estudianteId to nuevo), errores = it.errores + (estudianteId to errores))
    }

    fun definitiva(campos: CamposCortes): Double =
        campos.comoLista().zip(PORCENTAJES_CORTES).sumOf { (texto, porcentaje) ->
            (texto.aNumero()?.takeIf { it in 0.0..5.0 } ?: 0.0) * porcentaje / 100
        }

    fun guardar() {
        val estado = _uiState.value
        val errores = estado.campos.mapValues { (_, campos) ->
            campos.comoLista().mapIndexedNotNull { indice, texto ->
                val valor = texto.aNumero()
                if (texto.isNotBlank() && (valor == null || valor !in 0.0..5.0)) indice else null
            }.toSet()
        }.filterValues { it.isNotEmpty() }
        if (errores.isNotEmpty()) {
            _uiState.update { it.copy(errores = errores) }
            viewModelScope.launch { _eventos.emit(UiEvent.Mensaje("Revisa las notas en rojo: deben ir de 0.0 a 5.0")) }
            return
        }

        val notas = estado.campos.map { (id, c) ->
            NotasCortesInput(id, c.corte1.aNumero(), c.corte2.aNumero(), c.corte3.aNumero())
        }
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            try {
                mostrar(guardarNotas(materiaId, notas))
                _eventos.emit(UiEvent.Mensaje("Notas guardadas"))
            } catch (e: Exception) {
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudieron guardar las notas"))
            } finally {
                _uiState.update { it.copy(guardando = false) }
            }
        }
    }
}
