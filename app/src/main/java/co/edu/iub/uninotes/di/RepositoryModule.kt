package co.edu.iub.uninotes.di

import co.edu.iub.uninotes.data.local.RecordatorioRepositoryImpl
import co.edu.iub.uninotes.data.repository.ActividadRepositoryImpl
import co.edu.iub.uninotes.data.repository.ApunteRepositoryImpl
import co.edu.iub.uninotes.data.repository.AuthRepositoryImpl
import co.edu.iub.uninotes.data.repository.CalificacionRepositoryImpl
import co.edu.iub.uninotes.data.repository.HorarioRepositoryImpl
import co.edu.iub.uninotes.data.repository.MateriaRepositoryImpl
import co.edu.iub.uninotes.data.repository.MatriculaRepositoryImpl
import co.edu.iub.uninotes.data.repository.ProyeccionRepositoryImpl
import co.edu.iub.uninotes.data.repository.UsuarioRepositoryImpl
import co.edu.iub.uninotes.domain.repository.ActividadRepository
import co.edu.iub.uninotes.domain.repository.RecordatorioRepository
import co.edu.iub.uninotes.domain.repository.ApunteRepository
import co.edu.iub.uninotes.domain.repository.AuthRepository
import co.edu.iub.uninotes.domain.repository.CalificacionRepository
import co.edu.iub.uninotes.domain.repository.HorarioRepository
import co.edu.iub.uninotes.domain.repository.MateriaRepository
import co.edu.iub.uninotes.domain.repository.MatriculaRepository
import co.edu.iub.uninotes.domain.repository.ProyeccionRepository
import co.edu.iub.uninotes.domain.repository.UsuarioRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds @Singleton
    abstract fun bindUsuarioRepository(impl: UsuarioRepositoryImpl): UsuarioRepository

    @Binds @Singleton
    abstract fun bindMateriaRepository(impl: MateriaRepositoryImpl): MateriaRepository

    @Binds @Singleton
    abstract fun bindMatriculaRepository(impl: MatriculaRepositoryImpl): MatriculaRepository

    @Binds @Singleton
    abstract fun bindHorarioRepository(impl: HorarioRepositoryImpl): HorarioRepository

    @Binds @Singleton
    abstract fun bindCalificacionRepository(impl: CalificacionRepositoryImpl): CalificacionRepository

    @Binds @Singleton
    abstract fun bindProyeccionRepository(impl: ProyeccionRepositoryImpl): ProyeccionRepository

    @Binds @Singleton
    abstract fun bindActividadRepository(impl: ActividadRepositoryImpl): ActividadRepository

    @Binds @Singleton
    abstract fun bindApunteRepository(impl: ApunteRepositoryImpl): ApunteRepository

    @Binds @Singleton
    abstract fun bindRecordatorioRepository(impl: RecordatorioRepositoryImpl): RecordatorioRepository
}
