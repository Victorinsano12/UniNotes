package co.edu.iub.uninotes.data.remote

import co.edu.iub.uninotes.data.remote.request.ActividadRequest
import co.edu.iub.uninotes.data.remote.response.ActividadResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ActividadApi {
    @GET("actividades/publicadas")
    suspend fun publicadas(@Query("materia_id") materiaId: Int?): List<ActividadResponse>

    @POST("actividades")
    suspend fun crear(@Body actividad: ActividadRequest): ActividadResponse

    @PUT("actividades/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body actividad: ActividadRequest): ActividadResponse

    @DELETE("actividades/{id}")
    suspend fun eliminar(@Path("id") id: Int)

    @GET("actividades/mias")
    suspend fun mias(@Query("estado") estado: String?, @Query("materia_id") materiaId: Int?): List<ActividadResponse>

    @POST("actividades/{id}/completar")
    suspend fun completar(@Path("id") id: Int): ActividadResponse

    @DELETE("actividades/{id}/completar")
    suspend fun desmarcar(@Path("id") id: Int): ActividadResponse
}
