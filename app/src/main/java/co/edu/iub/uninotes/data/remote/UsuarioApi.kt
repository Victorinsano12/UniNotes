package co.edu.iub.uninotes.data.remote

import co.edu.iub.uninotes.data.remote.request.EstadoUsuarioRequest
import co.edu.iub.uninotes.data.remote.request.UsuarioRequest
import co.edu.iub.uninotes.data.remote.response.UsuarioResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface UsuarioApi {
    @GET("usuarios")
    suspend fun listar(@Query("rol") rol: String?, @Query("q") busqueda: String?): List<UsuarioResponse>

    @GET("usuarios/{id}")
    suspend fun obtener(@Path("id") id: Int): UsuarioResponse

    @POST("usuarios")
    suspend fun crear(@Body usuario: UsuarioRequest): UsuarioResponse

    @PUT("usuarios/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body usuario: UsuarioRequest): UsuarioResponse

    @PATCH("usuarios/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: Int, @Body estado: EstadoUsuarioRequest): UsuarioResponse

    @POST("usuarios/{id}/restablecer-password")
    suspend fun restablecerPassword(@Path("id") id: Int): UsuarioResponse

    @DELETE("usuarios/{id}")
    suspend fun eliminar(@Path("id") id: Int)
}
