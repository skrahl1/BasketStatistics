BasketStatistics PRO

Aplicación Android desarrollada en Java para la gestión de equipos de baloncesto. Permite administrar la planilla de jugadores en la nube (Firebase Authentication + Cloud Firestore), registrar una bitácora de partidos sin internet (SQLite), gestionar entrenamientos en cancha con reloj de posesión FIBA en segundo plano (Thread + Audio), sortear desafíos mediante acelerómetro y geolocalizar canchas con GPS y OpenStreetMap (osmdroid).

Requisitos de Ejecución

IDE: Android Studio (2025/2026)

Lenguaje: Java

Android Gradle Plugin (AGP): 9.0.0

Compile SDK / Target SDK: API 36 (Android 16)

Min SDK: API 24 (Android 7.0+)

Dependencias principales:

Firebase Authentication & Cloud Firestore

Google Play Services Location (play-services-location:21.3.0)

OpenStreetMap (osmdroid-android:6.1.20)

Material Components & AndroidX (ConstraintLayout, RecyclerView, CardView)

Arquitectura y Almacenamiento Dual

Firebase Authentication + Cloud Firestore (Nube):

Gestiona el registro, inicio y cierre de sesión de entrenadores/capitanes.

Almacena el plantel de jugadores (colección jugadores) vinculados mediante el uid del usuario autenticado y protegidos con Reglas de Seguridad en servidor.

SQLite Local (PartidoDbHelper):

Almacena la bitácora de partidos (tabla partidos) de forma 100 % offline, ideal para gimnasios y recintos cerrados sin cobertura móvil. Los datos persisten al cerrar la aplicación.

Listado de Activities e Intents

Activities Funcionales (6)

LoginActivity — Inicio de sesión con Firebase Auth.

RegisterActivity — Registro de nuevas cuentas con validaciones.

MainActivity — Dashboard Pro del plantel (Firestore + métricas del equipo).

DetalleJugadorActivity — Ficha de scouting, foto desde galería y acciones técnicas.

PartidosActivity — Bitácora de partidos offline con CRUD completo en SQLite.

CanchaEntrenamientoActivity — Reloj FIBA 24s/14s (Thread), Audio, Acelerómetro y GPS/Mapa.

Intents Explícitos

LoginActivity ➔ RegisterActivity (navegación a registro).

LoginActivity / RegisterActivity ➔ MainActivity (acceso tras autenticación).

MainActivity ➔ DetalleJugadorActivity (transferencia de datos del jugador mediante putExtra: nombre, dorsal, posición y promedio PPG).

MainActivity ➔ PartidosActivity (acceso a bitácora SQLite).

MainActivity ➔ CanchaEntrenamientoActivity (acceso a herramientas de cancha).

Intents Implícitos (6)

Galería de imágenes (ACTION_GET_CONTENT, image/*): Selección de foto para la ficha del jugador.

Compartir ficha (ACTION_SEND, text/plain): Envío de resumen estadístico a WhatsApp u otras apps.

Correo electrónico (ACTION_SENDTO, mailto:): Envío de reporte al cuerpo técnico.

Marcador telefónico (ACTION_DIAL, tel:): Llamada rápida al delegado del equipo.

Navegador web (ACTION_VIEW, https://): Acceso al reglamento oficial FIBA.

Mapas externos (ACTION_VIEW, geo:lat,lon): Apertura de las coordenadas GPS de la cancha en Google Maps.

Pasos de Compilación y Prueba

Instalación mediante APK

Descargar el archivo BasketStatistics_Ultimate.apk desde la entrega del curso o la carpeta app/build/outputs/apk/debug/.

Instalar en un dispositivo Android físico (habilitando instalación desde orígenes desconocidos).

Compilación desde código fuente

Clonar el repositorio y abrirlo en Android Studio.

Asegurar la presencia del archivo app/google-services.json vinculado a un proyecto de prueba autorizado en Firebase Console.

Sincronizar Gradle (Sync Now) y compilar mediante Build → Generate App Bundles or APKs → Generate APKs.

Flujo rápido de prueba

Auth y Firestore: Crear una cuenta de prueba (ejemplo@prueba.com, clave mínimo 6 caracteres), agregar jugadores con Spinner de posición y comprobar la validación de dorsal duplicado.

Ficha e Intents: Tocar un jugador en el listado para abrir su ficha, cargar una foto y probar los botones de compartir/correo/FIBA.

SQLite Offline: Ingresar a Partidos (Offline), registrar un partido usando RadioButton, CheckBox y RatingBar, cerrar la app sin internet y volver a abrirla para verificar persistencia.

Cancha Pro: Iniciar el reloj de 24s (verificar ProgressBar y audio de silbato/chicharra), agitar el teléfono para sortear un desafío MVP y presionar Ubicar mi cancha para aceptar permisos GPS y ver el marcador en el mapa.

Capturas de pantalla (evidencia)

<img width="717" height="1600" alt="WhatsApp Image 2026-12-01 at 11 37 29 (1)" src="https://github.com/user-attachments/assets/db113c14-2cc6-4e9c-a00e-703d9a4551bd" />
<img width="784" height="1599" alt="WhatsApp Image 2026-12-01 at 11 37 29" src="https://github.com/user-attachments/assets/76311af0-7e76-4a58-a851-25db5f57ab1e" />
<img width="540" height="1098" alt="WhatsApp Image 2026-12-01 at 11 10 34 (1)" src="https://github.com/user-attachments/assets/009795fa-e714-420f-ba52-1b0cd31a81e5" />
<img width="540" height="1102" alt="WhatsApp Image 2026-12-01 at 11 10 34" src="https://github.com/user-attachments/assets/47586318-547b-4ec4-a996-e29aa6572c87" />
