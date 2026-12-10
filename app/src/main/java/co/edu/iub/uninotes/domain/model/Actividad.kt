package co.edu.iub.uninotes.domain.model

import java.time.LocalDateTime

enum class TipoActividad(val etiqueta: String) {
    TAREA("Tarea"),
    ENTREGA("Entrega"),
    EXAMEN("Examen")
}

enum class EstadoActividad(val etiqueta: String) {
    PENDIENTE("Pendiente"),
    COMPLETADA("Completada"),
    VENCIDA("Vencida")
}

data class Actividad(
    val id: Int,
    val materiaId: Int,
    val materiaNombre: String,
    val color: String,
    val titulo: String,
    val descripcion: String,
    val tipo: TipoActividad,
    val fechaLimite: LocalDateTime,
    val estado: EstadoActividad?,
    val completadas: Int?,
    val totalEstudiantes: Int?
)

data class ActividadInput(
    val materiaId: Int,
    val titulo: String,
    val descripcion: String,
    val tipo: TipoActividad,
    val fechaLimite: LocalDateTime
)
