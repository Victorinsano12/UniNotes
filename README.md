# UniNotes — App móvil (Android / Kotlin)

App de gestión académica universitaria: el administrador organiza usuarios, módulos, matrículas y horarios;
el docente registra notas y publica actividades; el estudiante consulta sus notas, su horario,
proyecta cuánto necesita para aprobar y guarda apuntes con fotos.

Proyecto final de *Diseño y Desarrollo de Aplicaciones Móviles*.

**Integrantes:** Victor Amaranto - Esteban Gomez

**Backend:** repositorio `UniNotes-backend` (Python + FastAPI + MySQL).
La app ya viene conectada al backend publicado en https://victortilla.pythonanywhere.com/,
así que **solo hay que abrirla en Android Studio y ejecutarla**.

---

## Roles y módulos

Cada rol ve en la pantalla de inicio solo los módulos que le corresponden.

| # | Módulo | Admin | Docente | Estudiante |
|---|--------|:---:|:---:|:---:|
| 1 | Autenticación: inicio de sesión, primer ingreso, perfil, cambiar contraseña, panel de inicio por rol | ✔ | ✔ | ✔ |
| 2 | Usuarios: crear, editar, cambiar rol, activar o desactivar, restablecer contraseña | ✔ | | |
| 3 | Módulos académicos: catálogo por carrera y semestre, asignar docentes, horario del módulo | ✔ | ✔ | ✔ |
| 4 | Matrículas: buscar estudiante por cédula y matricularle módulos | ✔ | | |
| 5 | Horario: el admin programa las clases; docente y estudiante ven el suyo | ✔ | ✔ | ✔ |
| 6 | Calificaciones: el docente carga las notas de 3 cortes y ve estudiantes en riesgo; el estudiante consulta y descarga su boletín PDF | | ✔ | ✔ |
| 7 | Proyección: cuánto necesita sacar el estudiante para llegar a su meta | | | ✔ |
| 8 | Actividades: el docente publica tareas y exámenes; el estudiante las marca como completadas y recibe recordatorios | | ✔ | ✔ |
| 9 | Apuntes con fotos: cámara o galería, máximo 5 por apunte | | | ✔ |

**Primer ingreso:** la contraseña inicial de todo usuario creado por el administrador es su **cédula**.
La primera vez que entra, la app le obliga a cambiarla.

---

## Cuentas de prueba

| Rol | Usuario (cédula) | Contraseña | Nota |
|-----|------------------|------------|------|
| Administrador | `1000000001` | `admin1234` | |
| Docente | `2000000001` | `docente123` | Laura Gómez, con módulos, estudiantes y notas |
| Docente | `2000000002` | `2000000002` | Carlos Pérez, primer ingreso |
| Estudiante | `1100000001` | `estudiante123` | Ana Torres, con notas, actividades y apuntes |
| Estudiante | `1100000002` | `1100000002` | Primer ingreso |

---

## Cómo ejecutar

### Requisitos
- Android Studio reciente (trae su propio JDK).
- Celular o emulador con **Android 8.0 (API 26)** o superior.
- Conexión a internet (la app usa el backend en la nube).

### Pasos
1. Abre esta carpeta en Android Studio (**File → Open**) y espera a que termine la sincronización de Gradle.
2. Elige un emulador o conecta un celular con la depuración USB activada.
3. Pulsa **Run ▶**.
4. Ingresa con una de las cuentas de prueba.

Desde la terminal también se puede compilar con:
```
.\gradlew.bat assembleDebug
```
El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

### Dirección del backend
Se configura en `app/build.gradle.kts`:

```kotlin
val urlBackend = "https://victortilla.pythonanywhere.com/"
```

Para usar el backend en el propio PC (ver el README del backend), cámbiala por:
- Emulador: `http://10.0.2.2:8000/`
- Celular físico en la misma red Wi-Fi: `http://IP_DEL_PC:8000/`

---

## Arquitectura

Clean Architecture con MVVM:

```
co.edu.iub.uninotes
├── data
│   ├── local          SessionManager (token y usuario), compresión de fotos, recordatorios
│   ├── remote         Apis de Retrofit, request/, response/, AuthInterceptor, llamarApi
│   ├── mapper         request/ y response/ (DTO <-> modelo de dominio)
│   └── repository     Implementaciones de los repositorios
├── di                 Módulos de Hilt
├── domain
│   ├── model          Modelos del negocio
│   ├── repository     Interfaces de los repositorios
│   └── usecase        Un caso de uso por acción, agrupados por módulo
├── navigation         Rutas y NavHost
└── ui
    ├── components     Componentes reutilizables
    ├── screens        Pantallas por módulo (XRoute + XScreen)
    ├── state          UiState por módulo y UiEvent
    ├── viewModel      ViewModels por módulo
    ├── theme          Colores, tipografía y tema
    └── util           Formatos, búsqueda sin tildes y boletín PDF
```

**Flujo de un botón:** `Screen` → `ViewModel` → `UseCase` → `Repository` → `Api` (Retrofit) → backend → base de datos.
La respuesta regresa por el mismo camino, los *mappers* la convierten a modelo de dominio
y el `ViewModel` actualiza el `UiState`, que la pantalla dibuja.

**Manejo de errores:** `llamarApi { }` convierte cualquier error (sin conexión, 400, 403, 404, 409...)
en una `AppException` con el mensaje en español que envía el backend. El `ViewModel` lo muestra
en un *Snackbar* o en la pantalla de error con el botón **Reintentar**.
Si el token vence (401), la sesión se cierra y la app vuelve al inicio de sesión.

**Librerías:** Jetpack Compose + Material 3, Navigation Compose, Hilt, Retrofit + Gson, OkHttp, Coil.
