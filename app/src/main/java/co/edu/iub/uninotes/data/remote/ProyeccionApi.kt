package co.edu.iub.uninotes.data.remote

import co.edu.iub.uninotes.data.remote.request.MetaRequest
import co.edu.iub.uninotes.data.remote.response.ProyeccionResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ProyeccionApi {
    @GET("proyeccion")
    suspend fun resumen(): List<ProyeccionResponse>

    @GET("proyeccion/{materiaId}")
    suspend fun detalle(@Path("materiaId") materiaId: Int, @Query("meta") meta: Double?): ProyeccionResponse

    @PUT("proyeccion/{materiaId}/meta")
    suspend fun guardarMeta(@Path("materiaId") materiaId: Int, @Body meta: MetaRequest): ProyeccionResponse
}
