# MPAZ NEB

Aplicación Android de nivelación en Lectura y Matemática para estudiantes de 1.° a 4.° básico de la Escuela Escritora Marcela Paz. Se poseen cuatro perfiles: docente crea las actividades, asistente de aula las asigna, estudiante las responde con intentos y retroalimentación, y administrador revisa las cuentas nuevas y los cambios de contraseña.

Proyecto del caso semestral de Desarrollo de Aplicaciones Móviles (DSY1105), Duoc UC. Todos los datos son ficticios: no hay nombres reales, RUT, diagnósticos ni notas.

## Integrantes:

- Javier Espinoza
- Luis Laffertte
- Benjamín Neira

## Funcionalidades implementadas:

### General

- Pantalla de carga con el logo de la escuela y el texto "Cargando...".
- Inicio de sesión en una sola ventana, con usuario y contraseña revisados en el microservicio (si no hay conexión, se revisan en la base de datos local). Cada campo valida desde el ViewModel y muestra un ícono y un mensaje de error. Según el tipo de usuario, cada perfil entra a su propia pantalla.
- Crear cuenta desde el inicio de sesión (con nombre y curso si es estudiante). La cuenta queda pendiente hasta que el administrador la acepta o la rechaza.
- ¿Olvidaste tu contraseña?: se pide una contraseña nueva, que el administrador acepta o rechaza.
- Mi perfil en los cuatro perfiles: cambiar el alias y la contraseña.
- Ícono de ojo para mostrar u ocultar las contraseñas, y fondo animado en el inicio de sesión.
- Salir de la sesión con confirmación en los cuatro perfiles.
- Diseño adaptable a teléfono y tableta (Window Size Class), y desplazamiento en horizontal.

### Estudiante

- Mis actividades: lista de las actividades asignadas al estudiante, con su estado y los intentos usados ("Intentos: N de M"). Para comenzar se ingresa el código temporal que entrega la asistente de aula.
- Instrucciones y preguntas de Lectura (con texto de lectura) y de Matemática, con alternativas A, B y C, y una barra de avance.
- Respuesta obligatoria: no se puede avanzar sin elegir una alternativa (ícono + mensaje de aviso).
- Confirmación antes de enviar, control de intentos (Reintentar o Siguiente) y retroalimentación por pregunta.
- Pantallazo desde la Galería: el estudiante adjunta un pantallazo de la pregunta que más le costó.
- Guardar resumen en Archivos: crea un archivo de texto con el resultado del intento.
- Al final de la retroalimentación se muestra un Pokémon al azar desde la PokeAPI, con su nombre y su imagen ("Tu Pokémon de hoy: ...").

### Docente (Administración pedagógica)

- Catálogo de actividades con filtros por módulo, curso, contenido y dificultad.
- Resumen con tarjetas de disponibles, desactivadas y borradores que filtran la lista, y búsqueda por nombre o código.
- Crear y editar actividades con formulario validado por campo (código LEC-### o MAT-### según el módulo, cantidad de preguntas e intentos permitidos), y agregar o quitar preguntas.
- Activar o desactivar una actividad; el estudiante solo ve las disponibles.
- Revisar una actividad con todas sus preguntas.
- Eliminar una actividad, con confirmación.
- Cada cambio se guarda en Room y se envía al microservicio (crear, editar, activar o desactivar y eliminar). Si no hay conexión, queda pendiente y se vuelve a enviar con "Reintentar".

### Asistente de aula

- Asignaciones: lista de actividades asignadas a estudiantes ficticios, con estado (pendiente, en desarrollo, finalizada).
- Asignar actividad: elegir una actividad con filtros, un estudiante, la hora límite y los minutos de duración. Se genera un código temporal de 6 dígitos, que se puede copiar al portapapeles.
- Resumen de la asignación con las respuestas, aciertos y errores.

### Administrador

- Cambios de contraseña: lista de las solicitudes de «¿Olvidaste tu contraseña?», para aceptarlas o rechazarlas con confirmación.
- Cuentas nuevas: lista de las cuentas creadas desde el inicio de sesión, para aceptarlas eligiendo el rol (docente, asistente o estudiante) o rechazarlas, con confirmación.
- En teléfono se muestra una tarjeta por solicitud y en tableta una tabla.

## Aspectos técnicos

- Lenguaje y UI: Kotlin + Jetpack Compose (Material 3).
- Arquitectura MVVM: cada pantalla recibe su ViewModel; el estado vive en StateFlow y la validación está en los ViewModels, no en las pantallas.
- Navegación: Navigation Compose con rutas centralizadas en navigation/Screen.kt.
- Persistencia local: Room, base mpazneb_database con 7 tablas (usuarios, actividades, preguntas, resultados, estudiantes, asignaciones y respuestas). Los datos de ejemplo se cargan la primera vez que se abre la app.
- Animaciones: cambio de color al elegir una alternativa (animateColorAsState) y mensajes que aparecen con AnimatedVisibility.
- Recursos nativos: Galería (GetContent + Coil para mostrar la imagen) y Archivos (CreateDocument). No se usan cámara, micrófono, GPS ni contactos, como pide el caso. También se usa el portapapeles para copiar el código temporal y se pide el permiso de red local para llegar al microservicio.
- Consumo de API: Retrofit + Gson, con RetrofitInstance y ApiService para el microservicio, y PokeApiInstance y PokeApiService para la PokeAPI (carpeta data/remote).
- Microservicio propio: Spring Boot en la carpeta mpaz-neb-api, con base H2 por defecto y un perfil oracle para Oracle Autonomous Database.
- Pruebas unitarias: Kotest, MockK y kotlinx-coroutines-test.

## Endpoints utilizados:

### Microservicio propio (Spring Boot)

URL desde el emulador: http://10.0.2.2:8080. Documentación en Swagger: http://localhost:8080/swagger-ui.html

| Método | Ruta | Uso en la app |
|---|---|---|
| GET | /api/actividad | Listar las actividades del servidor |
| GET | /api/actividad?search={código} | Buscar una actividad por su código |
| POST | /api/actividad | Crear una actividad |
| PUT | /api/actividad/{id} | Editar, activar o desactivar una actividad |
| DELETE | /api/actividad/{id} | Eliminar una actividad |
| GET | /api/pregunta?actividad={código} | Listar las preguntas de una actividad |
| POST | /api/pregunta | Crear una pregunta |
| DELETE | /api/pregunta/{id} | Eliminar una pregunta |
| POST | /api/usuario/login | Iniciar sesión |
| PUT | /api/usuario/{usuario}/perfil | Cambiar el alias y la contraseña en Mi perfil |
| POST | /api/solicitud | Enviar «¿Olvidaste tu contraseña?» |
| GET | /api/solicitud | Listar los cambios de contraseña pendientes |
| PUT | /api/solicitud/{id}/aceptar | Aceptar un cambio de contraseña |
| PUT | /api/solicitud/{id}/rechazar | Rechazar un cambio de contraseña |
| POST | /api/cuenta | Enviar una cuenta nueva desde «Crear cuenta» |
| GET | /api/cuenta | Listar las cuentas nuevas pendientes |
| PUT | /api/cuenta/{id}/aceptar | Aceptar una cuenta nueva con su rol |
| DELETE | /api/cuenta/{id} | Rechazar una cuenta nueva |

### API externa (PokeAPI)

| Método | URL | Uso en la app |
|---|---|---|
| GET | https://pokeapi.co/api/v2/pokemon/{id} | Pokémon al azar (id entre 1 y 151) al final de la retroalimentación |

## Estructura de carpetas:

La app móvil está en la carpeta app y el microservicio en la carpeta mpaz-neb-api.

```
app/src/main/java/com/example/mpaz_real_real/
├── data/local/        Room: AppDatabase, dao/, entity/ y datos de ejemplo
├── data/model/        respuestas de las API (ActividadResponse, Pokemon) y datos de usuarios, solicitudes y cuentas
├── data/remote/       Retrofit: RetrofitInstance, ApiService, PokeApiInstance y PokeApiService
├── model/             clases de datos y estados de pantalla (UiState)
├── navigation/        Screen.kt (rutas) y AppNavigation.kt (NavHost)
├── repository/        ActividadRepository, PokemonRepository, UsuarioRepository, SolicitudRepository y usuarios de prueba
├── ui/components/     componentes reutilizables
├── ui/screen/         pantallas
├── ui/theme/          colores, tipografía y tema
├── ui/utils/          utilidades de diseño (tamaño de ventana, colores por módulo)
└── viewmodel/         Carga, Login, Actividad y Catalogo
```

## Pasos para ejecutar:

1. Clonar el repositorio: git clone https://github.com/luisillo07/MPAZ-NEB.git
2. Levantar el microservicio: entrar a la carpeta mpaz-neb-api y ejecutar ./mvnw spring-boot:run (en Windows, mvnw.cmd spring-boot:run). Queda en el puerto 8080. Para usar Oracle en vez de H2, agregar -Dspring-boot.run.profiles=oracle y definir las variables de entorno ORACLE_TNS, ORACLE_WALLET y ORACLE_PASSWORD.
3. Abrir la carpeta del proyecto en Android Studio y esperar a que termine Gradle Sync.
4. Elegir un emulador con Android 10 (API 29) o superior.
5. Seleccionar la configuración app y presionar Run. Si el emulador pide el permiso de red local, aceptarlo.
6. Ingresar con alguna de las cuentas de prueba:

- Administración pedagógica: Usuario: docente, Contraseña: 1234
- Asistente de aula: Usuario: asistente1, Contraseña: 1234.1 / asistente2, Contraseña: 1234.2
- Estudiante: Usuario: estudiante1, Contraseña: 1234.1 (estudianteN donde N llega hasta 6)
- Administrador: Usuario: administrador, Contraseña: 1234

Sin el microservicio la app igual funciona con Room y las cuentas de prueba, y el Catálogo muestra "Sin conexión". Crear cuenta, ¿Olvidaste tu contraseña?, Mi perfil y el administrador necesitan el microservicio.

Si la app ya estaba instalada con una versión anterior, conviene desinstalarla antes de ejecutar, para que se carguen los datos de ejemplo nuevos.

## Pruebas unitarias:

146 pruebas en app/src/test, sobre los ViewModels y los estados de pantalla, con la base de datos y las API reemplazadas por MockK. Se corren con Build Variants en debug y clic derecho en com.example.mpaz_real_real (test) → Run 'Tests in 'com.example.mpaz_real_real'', o en Run Anything con gradle :app:testDebugUnitTest. Cobertura de líneas: viewmodel 95 % y model 96 %.

![Cobertura de las pruebas](docs/capturas/cobertura.png)

## APK firmado y llave:

- APK firmado en la variante release: app/release/app-release.apk. La firma está configurada en app/build.gradle.kts (signingConfigs), que lee las contraseñas desde keystore.properties en la raíz del proyecto; ese archivo no se sube (está en .gitignore).
- Llave: keystore/mpaz-neb.jks (las contraseñas no están en el repositorio)
- Para generarlo: Build Variants en release → Build → Generate App Bundles or APKs → Generate APKs.

![APK firmado y llave .jks](docs/capturas/apk-firmado.png)

## Trabajo colaborativo:

- Tablero de Trello
- Commits en main