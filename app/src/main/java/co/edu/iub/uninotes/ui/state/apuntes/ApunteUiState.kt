package co.edu.iub.uninotes.ui.state.apuntes

import co.edu.iub.uninotes.domain.model.Apunte
import co.edu.iub.uninotes.domain.model.Materia

const val MAX_FOTOS = 5

data class ApuntesUiState(
    val apuntes: List<Apunte> = emptyList(),
    val materias: List<Materia> = emptyList(),
    val filtroMateria: Materia? = null,
    val busqueda: String = "",
    val cargando: Boolean = false,
    val error: String? = null
)

data class ApunteFormUiState(
    val id: Int? = null,
    val materias: List<Materia> = emptyList(),
    val materia: Materia? = null,
    val titulo: String = "",
    val contenido: String = "",
    val errorMateria: String? = null,
    val errorTitulo: String? = null,
    val cargando: Boolean = false,
    val guardando: Boolean = false
) {
    val esEdicion get() = id != null
}

data class ApunteDetalleUiState(
    val apunte: Apunte? = null,
    val cargando: Boolean = false,
    val subiendoFoto: Boolean = false,
    val error: String? = null
) {
    val puedeAgregarFotos: Boolean get() = (apunte?.fotos?.size ?: 0) < MAX_FOTOS
}
