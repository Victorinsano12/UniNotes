# Manual de usuario — UniNotes

## ¿Qué es UniNotes?

UniNotes es una aplicación móvil para Android que organiza la vida académica de una universidad en un solo lugar:
usuarios, módulos, matrículas, horarios, notas, actividades y apuntes.

**¿Para qué sirve?** Para que el estudiante sepa en todo momento cómo va en cada módulo, cuánto necesita
para aprobar y qué tiene pendiente; para que el docente registre notas y detecte a tiempo a los estudiantes
en riesgo; y para que el administrador organice el semestre.

**¿A quién va dirigida?** A tres tipos de usuario:

| Rol | Qué hace en la app |
|---|---|
| **Administrador** | Crea usuarios, organiza los módulos por carrera, asigna docentes, matricula estudiantes y programa los horarios. |
| **Docente** | Consulta sus módulos y estudiantes, registra las notas de los 3 cortes y publica actividades. |
| **Estudiante** | Consulta sus módulos, notas, horario y actividades, proyecta su nota y guarda apuntes con fotos. |

**Requisitos:** celular con Android 8.0 o superior y conexión a internet.

**Cuentas de prueba**

| Rol | Cédula | Contraseña |
|---|---|---|
| Administrador | 1000000001 | admin1234 |
| Docente | 2000000001 | docente123 |
| Estudiante | 1100000001 | estudiante123 |

**Convenciones de la app**
- Desliza hacia abajo en una lista para actualizarla.
- La flecha de la barra superior regresa a la pantalla anterior.
- Los mensajes de confirmación o de error aparecen en la parte inferior de la pantalla.
- Antes de borrar algo, la app siempre pide confirmación.

---

## Módulo 1. Autenticación

**Propósito:** permitir que cada persona entre con su cédula, proteger su cuenta con una contraseña propia
y mostrarle solo las opciones de su rol.

### Pantalla 1.1 — Inicio de sesión
![Inicio de sesión](manual/01_login.png)

Es la primera pantalla al abrir la app. Pide la **cédula** y la **contraseña**. Permite mostrar u ocultar la
contraseña con el ícono del ojo y entrar con el botón **Ingresar**. Si los datos son incorrectos o el usuario
está desactivado, la app muestra el motivo.

### Pantalla 1.2 — Primer ingreso (Crea tu contraseña)
![Primer ingreso](manual/02_primer_ingreso.png)

Aparece automáticamente la primera vez que entra un usuario creado por el administrador, cuya contraseña
inicial es su cédula. Obliga a crear una contraseña nueva antes de usar la app. La pantalla indica en vivo
qué requisitos cumple la contraseña.

### Pantalla 1.3 — Inicio
![Inicio administrador](manual/03_inicio_admin.png)
![Inicio docente](manual/04_inicio_docente.png)
![Inicio estudiante](manual/05_inicio_estudiante.png)

Se llega a ella después de iniciar sesión. Muestra un saludo, un resumen según el rol y el **Menú** con los
módulos disponibles:
- **Administrador:** total de estudiantes, docentes, módulos, módulos sin docente, carreras y usuarios inactivos.
- **Docente:** módulos que dicta, estudiantes, estudiantes sin notas y un aviso de los que van en riesgo.
- **Estudiante:** clases de hoy, promedio, créditos, actividades pendientes y sus módulos matriculados.

Al tocar un número del resumen se abre la sección relacionada. El ícono de la persona, arriba a la derecha, abre el perfil.

### Pantalla 1.4 — Mi perfil
![Mi perfil](manual/06_perfil.png)

Se abre desde el ícono de perfil en el inicio. Muestra los datos del usuario (nombre, cédula, rol, correo y
programa) y permite **Cambiar contraseña** y **Cerrar sesión**.

### Pantalla 1.5 — Cambiar contraseña
![Cambiar contraseña](manual/07_cambiar_password.png)

Se abre desde **Mi perfil → Cambiar contraseña**. Pide la contraseña actual y la nueva dos veces.

**Pasos para iniciar sesión por primera vez**
1. Escribe tu cédula y, como contraseña, tu misma cédula. Pulsa **Ingresar**.
2. En **Crea tu contraseña**, escribe una contraseña nueva que cumpla los requisitos y confírmala.
3. Pulsa **Guardar contraseña**. La app te lleva al **Inicio**.

---

## Módulo 2. Usuarios (Administrador)

**Propósito:** administrar las cuentas de docentes y estudiantes.

### Pantalla 2.1 — Usuarios
![Usuarios](manual/08_usuarios.png)

Se abre desde **Inicio → Usuarios**. Lista todos los usuarios con su cédula, rol y programa. Permite:
- Buscar por nombre o cédula (sin importar tildes ni mayúsculas) y filtrar por rol.
- Tocar un usuario para editarlo.
- Con el menú **⋮** de cada tarjeta: editar, **Activar/Desactivar**, **Restablecer contraseña** (vuelve a ser la cédula) y **Eliminar**.
- Crear un usuario con el botón **Nuevo usuario**.

### Pantalla 2.2 — Formulario de usuario
![Formulario de usuario](manual/09_usuario_form.png)

Se abre con el botón **Nuevo usuario** o tocando un usuario (editar). Campos: cédula, nombre, correo, rol y, para
estudiantes, **programa académico** (se elige de la oferta disponible) y semestre. Al editar se puede **cambiar el rol**.

**Pasos para crear un estudiante**
1. En **Usuarios**, pulsa **Nuevo usuario**.
2. Escribe la cédula y el nombre, elige el rol **Estudiante**, el programa y el semestre.
3. Pulsa **Crear usuario**. El estudiante entra con su cédula como contraseña y la cambia en su primer ingreso.

---

## Módulo 3. Módulos académicos

**Propósito:** organizar el catálogo de módulos por carrera y semestre, asignar quién los dicta y consultar
los módulos propios.

### Pantalla 3.1 — Módulos (Administrador)
![Módulos](manual/10_modulos.png)

Se abre desde **Inicio → Módulos**. Muestra el catálogo con código, nombre, créditos, carrera, semestre y docente.
Permite buscar, filtrar por carrera, abrir un módulo para editarlo y crear uno nuevo con **+**.

### Pantalla 3.2 — Formulario de módulo (Administrador)
![Formulario de módulo](manual/11_modulo_form.png)

Se abre con **+** o tocando un módulo. Campos: código, nombre, créditos, carrera, semestre, color y docente.
La **nota para aprobar** es fija en **3.0**. En la sección **Horario** se ven las clases del módulo y se pueden
agregar o editar con **Agregar clase**. Al editar aparece la opción **Eliminar módulo**.

### Pantalla 3.3 — Asignar docentes (Administrador)
![Asignar docentes](manual/12_asignar_docentes.png)

Se abre desde **Inicio → Asignar docentes**. Lista los módulos con su docente y permite buscar, filtrar por
carrera y activar **Solo sin docente**. Al tocar un módulo se abre la lista de docentes con cuántos módulos
dicta cada uno; también se puede **Quitar docente**.

![Elegir docente](manual/13_elegir_docente.png)

**Pasos para asignar un docente**
1. Entra a **Asignar docentes** y activa el filtro **Solo sin docente**.
2. Toca el módulo.
3. Elige el docente en la lista. Aparece el mensaje de confirmación y el módulo muestra su nuevo docente.

### Pantalla 3.4 — Mis módulos (Estudiante)
![Mis módulos estudiante](manual/14_mis_modulos_estudiante.png)

Se abre desde **Inicio → Mis módulos**. Muestra los módulos matriculados, sus créditos, docente y el total de créditos.

### Pantalla 3.5 — Mis módulos (Docente)
![Mis módulos docente](manual/15_mis_modulos_docente.png)

Se abre desde **Inicio → Mis módulos**. Muestra cada módulo que dicta con su carrera, semestre, horario,
número de estudiantes, promedio del curso y cuántos van en riesgo. Al tocar un módulo se abre su planilla de notas.

---

## Módulo 4. Matrículas (Administrador)

**Propósito:** inscribir a cada estudiante en los módulos que cursará.

### Pantalla 4.1 — Matrículas
![Buscar estudiante](manual/16_matriculas_buscar.png)

Se abre desde **Inicio → Matrículas**. Permite buscar al estudiante por cédula o nombre; mientras se escribe
aparecen sugerencias.

![Matrículas del estudiante](manual/17_matriculas_estudiante.png)

Al elegir el estudiante se muestra su tarjeta con programa, semestre, créditos usados (máximo 20) y sus
módulos matriculados. Con el botón **Matricular módulo** se abre el catálogo con buscador para agregar módulos, y cada módulo
matriculado se puede retirar con el ícono **⊖** si aún no tiene notas.

**Pasos para matricular un módulo**
1. Entra a **Matrículas** y escribe la cédula del estudiante. Toca su nombre.
2. Pulsa **Matricular módulo**, busca el módulo en el catálogo y pulsa **Matricular**.
3. El módulo pasa a la lista del estudiante y los créditos se actualizan. Si supera 20 créditos o ya lo tiene, la app lo indica.

---

## Módulo 5. Horario

**Propósito:** programar las clases de cada módulo y que cada usuario consulte su semana.

### Pantalla 5.1 — Programar horarios / Mi horario
![Horario](manual/18_horario.png)

Se abre desde **Inicio → Programar horarios** (administrador) o **Mi horario** (docente y estudiante).
Muestra las clases por día con hora, salón y módulo. El administrador ve todas las clases y puede crear
con **+** o editar tocando una clase; el docente y el estudiante ven solo las suyas.

### Pantalla 5.2 — Formulario de clase (Administrador)
![Formulario de clase](manual/19_horario_form.png)

Se abre con **+**, tocando una clase o desde **Formulario de módulo → Agregar clase**. Campos: módulo, día,
hora de inicio, hora de fin y salón. Al editar se puede **Eliminar clase**.

**Pasos para programar una clase**
1. Entra a **Programar horarios** y pulsa **+**.
2. Elige el módulo, el día, las horas y escribe el salón.
3. Pulsa **Crear clase**. Si el salón o el docente ya tienen clase a esa hora, la app muestra el cruce.

---

## Módulo 6. Calificaciones

**Propósito:** que el docente registre las notas de los tres cortes (30 %, 30 % y 40 %) y que el estudiante
consulte cómo va.

### Pantalla 6.1 — Cargar notas (Docente)
![Cargar notas](manual/20_cargar_notas.png)

Se abre desde **Inicio → Calificaciones**. Lista los módulos que dicta el docente. Al tocar uno se abre su planilla.

### Pantalla 6.2 — Planilla de notas (Docente)
![Planilla](manual/21_planilla.png)

Muestra las estadísticas del curso (promedio, aprobados, reprobados y gráfica) y la lista de estudiantes con
los campos **1.er corte**, **2.º corte** y **3.er corte**. La definitiva se calcula sola. Permite buscar un estudiante
y **Guardar notas**.

### Pantalla 6.3 — Mis estudiantes (Docente)
![Mis estudiantes](manual/22_mis_estudiantes.png)

Se abre desde **Inicio → Mis estudiantes** o desde el aviso rojo del inicio. Lista los estudiantes de todos
sus módulos con su nota acumulada y el porcentaje evaluado. Los que van por debajo de 3.0 aparecen primero
con la etiqueta **En riesgo**. Permite buscar y filtrar por **En riesgo** o por módulo.

### Pantalla 6.4 — Mis notas (Estudiante)
![Mis notas](manual/23_mis_notas.png)

Se abre desde **Inicio → Mis notas**. Muestra el promedio y cada módulo con su nota y estado. El botón
**Boletín PDF** genera el boletín y permite compartirlo o guardarlo.

### Pantalla 6.5 — Detalle de notas (Estudiante)
![Detalle de notas](manual/24_detalle_notas.png)

Se abre tocando un módulo en **Mis notas**. Muestra la nota de cada corte, su porcentaje y lo que aporta a la definitiva.

**Pasos para registrar notas**
1. Entra como docente a **Calificaciones** y toca el módulo.
2. Escribe las notas (de 0.0 a 5.0) en el corte correspondiente de cada estudiante.
3. Pulsa **Guardar notas**. El estudiante las verá en **Mis notas**.

---

## Módulo 7. Proyección (Estudiante)

**Propósito:** saber cuánto necesita sacar el estudiante en lo que falta para llegar a la nota que quiere.

### Pantalla 7.1 — Proyección
![Proyección](manual/25_proyeccion.png)

Se abre desde **Inicio → Proyección**. Muestra cada módulo con lo acumulado y el porcentaje que falta por evaluar.

### Pantalla 7.2 — Simula tu meta
![Simula tu meta](manual/26_proyeccion_detalle.png)

Se abre tocando un módulo. Permite mover la **meta** con la barra deslizante y ver al instante la nota necesaria en lo que falta.
Indica si la meta es alcanzable y permite guardarla.

**Pasos para proyectar una nota**
1. Entra a **Proyección** y toca un módulo.
2. Mueve la barra hasta la meta, por ejemplo 4.0.
3. Lee la nota que necesitas en los cortes pendientes y pulsa **Guardar meta**.

---

## Módulo 8. Actividades

**Propósito:** que el docente publique tareas, entregas y exámenes y que el estudiante lleve el control de sus pendientes.

### Pantalla 8.1 — Actividades (Docente)
![Actividades docente](manual/27_actividades_docente.png)

Se abre desde **Inicio → Actividades**. Lista las actividades publicadas por el docente. Permite crear con **Publicar**,
editar tocando una y eliminarla.

### Pantalla 8.2 — Formulario de actividad (Docente)
![Formulario de actividad](manual/28_actividad_form.png)

Campos: tipo (**Tarea**, **Entrega** o **Examen**), módulo, título, descripción, fecha y hora límite (no pueden estar en el pasado).

### Pantalla 8.3 — Mis actividades (Estudiante)
![Mis actividades](manual/29_mis_actividades.png)

Se abre desde **Inicio → Actividades**. Muestra las actividades de sus módulos con filtros **Todas**, **Pendientes**,
**Completadas** y **Vencidas**. La casilla de cada actividad la marca como completada. La app envía un recordatorio un día
antes de la fecha límite y 15 minutos antes de cada clase.

**Pasos para publicar una actividad**
1. Entra como docente a **Actividades** y pulsa **Publicar**.
2. Elige el módulo, escribe el título, el tipo y la fecha límite.
3. Pulsa **Publicar actividad**. Los estudiantes del módulo la verán en **Mis actividades**.

---

## Módulo 9. Apuntes (Estudiante)

**Propósito:** guardar apuntes de clase con fotos del tablero o del cuaderno.

### Pantalla 9.1 — Mis apuntes
![Mis apuntes](manual/30_apuntes.png)

Se abre desde **Inicio → Apuntes**. Lista los apuntes con su módulo y fecha. Permite buscar en el título o el contenido, abrir un apunte y crear uno con **Nuevo apunte**.

### Pantalla 9.2 — Formulario de apunte
![Formulario de apunte](manual/31_apunte_form.png)

Campos: módulo, título (obligatorio) y contenido. Después de crearlo se le pueden agregar hasta 5 fotos.

### Pantalla 9.3 — Detalle del apunte
![Detalle del apunte](manual/32_apunte_detalle.png)

Se abre tocando un apunte. Muestra el contenido y la sección **Fotos**. Permite agregar fotos con **Cámara** o
**Galería** (máximo 5), quitar una foto con la **X**, y editar o eliminar el apunte con los íconos de arriba.

### Pantalla 9.4 — Visor de fotos
![Visor de fotos](manual/33_foto_visor.png)

Se abre tocando una foto. La muestra en pantalla completa y permite pasar a las demás deslizando.

**Pasos para crear un apunte con foto**
1. Entra a **Apuntes** y pulsa **Nuevo apunte**.
2. Elige el módulo, escribe el título y el contenido. Pulsa **Crear apunte**.
3. Abre el apunte y, en **Fotos**, pulsa **Cámara** o **Galería**.
