package co.edu.iub.uninotes.data.mapper.request

import co.edu.iub.uninotes.data.remote.request.NotasCortesRequest
import co.edu.iub.uninotes.domain.model.NotasCortesInput

fun NotasCortesInput.toRequest() = NotasCortesRequest(
    estudianteId = estudianteId,
    corte1 = corte1,
    corte2 = corte2,
    corte3 = corte3
)
