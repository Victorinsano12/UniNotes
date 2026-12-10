package co.edu.iub.uninotes.di

import co.edu.iub.uninotes.BuildConfig
import co.edu.iub.uninotes.data.remote.ActividadApi
import co.edu.iub.uninotes.data.remote.ApunteApi
import co.edu.iub.uninotes.data.remote.AuthApi
import co.edu.iub.uninotes.data.remote.AuthInterceptor
import co.edu.iub.uninotes.data.remote.CalificacionApi
import co.edu.iub.uninotes.data.remote.HorarioApi
import co.edu.iub.uninotes.data.remote.MateriaApi
import co.edu.iub.uninotes.data.remote.MatriculaApi
import co.edu.iub.uninotes.data.remote.ProyeccionApi
import co.edu.iub.uninotes.data.remote.UsuarioApi
import com.google.gson.FieldNamingPolicy
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideGson(): Gson = GsonBuilder()
        .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        .create()

    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(gson: Gson, client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    @Provides @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)

    @Provides @Singleton
    fun provideUsuarioApi(retrofit: Retrofit): UsuarioApi = retrofit.create(UsuarioApi::class.java)

    @Provides @Singleton
    fun provideMateriaApi(retrofit: Retrofit): MateriaApi = retrofit.create(MateriaApi::class.java)

    @Provides @Singleton
    fun provideMatriculaApi(retrofit: Retrofit): MatriculaApi = retrofit.create(MatriculaApi::class.java)

    @Provides @Singleton
    fun provideHorarioApi(retrofit: Retrofit): HorarioApi = retrofit.create(HorarioApi::class.java)

    @Provides @Singleton
    fun provideCalificacionApi(retrofit: Retrofit): CalificacionApi = retrofit.create(CalificacionApi::class.java)

    @Provides @Singleton
    fun provideProyeccionApi(retrofit: Retrofit): ProyeccionApi = retrofit.create(ProyeccionApi::class.java)

    @Provides @Singleton
    fun provideActividadApi(retrofit: Retrofit): ActividadApi = retrofit.create(ActividadApi::class.java)

    @Provides @Singleton
    fun provideApunteApi(retrofit: Retrofit): ApunteApi = retrofit.create(ApunteApi::class.java)
}
