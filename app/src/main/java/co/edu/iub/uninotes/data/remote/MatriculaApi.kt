package co.edu.iub.uninotes.data.remote

import co.edu.iub.uninotes.data.remote.request.MatriculaRequest
import co.edu.iub.uninotes.data.remote.response.MatriculasEstudianteResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface MatriculaApi {
    @GET("matriculas/estudiante/{cedula}")
    suspend fun consultar(@Path("cedula") cedula: String): MatriculasEstudianteResponse

    @POST("matriculas")
    suspend fun matricular(@Body matricula: MatriculaRequest): MatriculasEstudianteResponse

    @DELETE("matriculas/{id}")
    suspend fun retirar(@Path("id") id: Int)
}
