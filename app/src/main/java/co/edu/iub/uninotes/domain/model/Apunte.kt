package co.edu.iub.uninotes.domain.model

import java.time.LocalDateTime

data class Foto(
    val id: Int,
    val url: String
)

data class Apunte(
    val id: Int,
    val materiaId: Int,
    val materiaNombre: String,
    val color: String,
    val titulo: String,
    val contenido: String,
    val creadoEn: LocalDateTime,
    val actualizadoEn: LocalDateTime,
    val fotos: List<Foto>
)

data class ApunteInput(
    val materiaId: Int,
    val titulo: String,
    val contenido: String
)
