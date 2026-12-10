package co.edu.iub.uninotes.ui.state.proyeccion

import co.edu.iub.uninotes.domain.model.Proyeccion

data class ProyeccionesUiState(
    val proyecciones: List<Proyeccion> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

data class ProyeccionDetalleUiState(
    val proyeccion: Proyeccion? = null,
    val meta: Float = 3.0f,
    val cargando: Boolean = false,
    val calculando: Boolean = false,
    val guardando: Boolean = false,
    val error: String? = null
) {
    val metaCambiada: Boolean
        get() = proyeccion != null && (!proyeccion.metaGuardada || kotlin.math.abs(proyeccion.meta - meta) > 0.001)
}
