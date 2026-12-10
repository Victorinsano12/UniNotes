package co.edu.iub.uninotes.data.remote.request

data class NotasCortesRequest(
    val estudianteId: Int,
    val corte1: Double?,
    val corte2: Double?,
    val corte3: Double?
)

data class GuardarNotasCortesRequest(val notas: List<NotasCortesRequest>)
