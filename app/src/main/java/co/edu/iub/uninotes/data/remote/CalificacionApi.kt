package co.edu.iub.uninotes.data.remote

import co.edu.iub.uninotes.data.remote.request.GuardarNotasCortesRequest
import co.edu.iub.uninotes.data.remote.response.DetalleCalificacionesResponse
import co.edu.iub.uninotes.data.remote.response.PlanillaCortesResponse
import co.edu.iub.uninotes.data.remote.response.ResumenCalificacionesResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface CalificacionApi {
    @GET("materias/{id}/notas")
    suspend fun planilla(@Path("id") materiaId: Int): PlanillaCortesResponse

    @PUT("materias/{id}/notas")
    suspend fun guardarNotas(@Path("id") materiaId: Int, @Body notas: GuardarNotasCortesRequest): PlanillaCortesResponse

    @GET("calificaciones")
    suspend fun resumen(): ResumenCalificacionesResponse

    @GET("calificaciones/{materiaId}")
    suspend fun detalle(@Path("materiaId") materiaId: Int): DetalleCalificacionesResponse
}
