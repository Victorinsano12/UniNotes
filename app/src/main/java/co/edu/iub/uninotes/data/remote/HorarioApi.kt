package co.edu.iub.uninotes.data.remote

import co.edu.iub.uninotes.data.remote.request.HorarioRequest
import co.edu.iub.uninotes.data.remote.response.HorarioResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface HorarioApi {
    @GET("horarios")
    suspend fun listar(@Query("materia_id") materiaId: Int?): List<HorarioResponse>

    @GET("horarios/mio")
    suspend fun miHorario(): List<HorarioResponse>

    @POST("horarios")
    suspend fun crear(@Body horario: HorarioRequest): HorarioResponse

    @PUT("horarios/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body horario: HorarioRequest): HorarioResponse

    @DELETE("horarios/{id}")
    suspend fun eliminar(@Path("id") id: Int)
}
