package co.edu.iub.uninotes.data.remote

import co.edu.iub.uninotes.data.remote.request.ApunteRequest
import co.edu.iub.uninotes.data.remote.response.ApunteResponse
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApunteApi {
    @GET("apuntes")
    suspend fun listar(@Query("materia_id") materiaId: Int?, @Query("q") busqueda: String?): List<ApunteResponse>

    @GET("apuntes/{id}")
    suspend fun obtener(@Path("id") id: Int): ApunteResponse

    @POST("apuntes")
    suspend fun crear(@Body apunte: ApunteRequest): ApunteResponse

    @PUT("apuntes/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body apunte: ApunteRequest): ApunteResponse

    @DELETE("apuntes/{id}")
    suspend fun eliminar(@Path("id") id: Int)

    @Multipart
    @POST("apuntes/{id}/fotos")
    suspend fun agregarFoto(@Path("id") id: Int, @Part foto: MultipartBody.Part): ApunteResponse

    @DELETE("apuntes/fotos/{fotoId}")
    suspend fun eliminarFoto(@Path("fotoId") fotoId: Int): ApunteResponse
}
