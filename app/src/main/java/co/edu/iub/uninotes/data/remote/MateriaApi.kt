package co.edu.iub.uninotes.data.remote

import co.edu.iub.uninotes.data.remote.request.AsignarDocenteRequest
import co.edu.iub.uninotes.data.remote.request.MateriaRequest
import co.edu.iub.uninotes.data.remote.response.MateriaResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface MateriaApi {
    @GET("materias")
    suspend fun listar(@Query("q") busqueda: String?): List<MateriaResponse>

    @GET("materias/programas")
    suspend fun programas(): List<String>

    @GET("materias/mias")
    suspend fun misMaterias(): List<MateriaResponse>

    @GET("materias/{id}")
    suspend fun obtener(@Path("id") id: Int): MateriaResponse

    @POST("materias")
    suspend fun crear(@Body materia: MateriaRequest): MateriaResponse

    @PUT("materias/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body materia: MateriaRequest): MateriaResponse

    @PATCH("materias/{id}/docente")
    suspend fun asignarDocente(@Path("id") id: Int, @Body datos: AsignarDocenteRequest): MateriaResponse

    @DELETE("materias/{id}")
    suspend fun eliminar(@Path("id") id: Int)
}
