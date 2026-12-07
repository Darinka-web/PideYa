# PideYa

**Eslogan:** Tu negocio, a un pedido de distancia.

Aplicación móvil nativa para Android desarrollada en **Kotlin + Jetpack Compose**. Integra en un solo proyecto las prácticas y mini proyectos del curso *2026_IS_Desarrollo Móvil Nativo*: formularios con persistencia, Room, cámara, galería, archivos, REST, red social, sensores, GPS/mapas, notificaciones, WorkManager y MVVM.

> **Alumna:** Angela Darinka Quiñonez Reyes · Matrícula 17000459  
> **Materia:** Desarrollo Móvil Nativo · FIM UAS  
> **Docente:** Gibrán Uriel Coronel

---

## Ficha técnica

| Elemento | Versión / valor |
|---|---|
| Lenguaje | Kotlin 2.2.10 |
| UI | Jetpack Compose + Material 3 |
| Compose BOM | 2026.02.01 |
| compileSdk / targetSdk | 36 (Android 16) |
| minSdk | 24 (Android 7.0) |
| JDK | OpenJDK 25 (JBR de Android Studio) |
| Gradle | 9.6.0 |
| Android Gradle Plugin | 9.4.1 |
| Arquitectura | MVVM + Repository + StateFlow |
| Persistencia local | Room 2.8.3 + SharedPreferences |
| Red | Retrofit 2.11.0 + Gson |
| Imágenes | Coil 2.7.0 |
| Trabajo en segundo plano | WorkManager 2.10.0 |
| Mapas | osmdroid 6.1.20 + OpenStreetMap |
| Navegación | Navigation Compose 2.9.5 |

---

## Actividades incluidas y pantalla que las resuelve

| Actividad | Tema | Pantalla / archivo |
|---|---|---|
| 2.2 | Entorno, SDK, emulador y Hello World | `ui/screens/BasicsScreens.kt` → `EntornoScreen` |
| 5.2 | Registro con formulario y persistencia | `BasicsScreens.kt` → `RegistroScreen` / `RegistroExitoScreen` |
| 7.1 | Room: catálogo con CRUD | `DataScreens.kt` → `RoomScreen` |
| 7.2 | Room: gestor de tareas y filtros | `DataScreens.kt` → `TareasScreen` |
| 8.2 | Galería remota con Coil y caché | `MediaScreens.kt` → `GaleriaScreen` |
| 8.3 | Cámara, permiso y guardado de fotos | `MediaScreens.kt` → `CamaraScreen` |
| 9.2 | Archivos internos y externos (SDCard) | `MediaScreens.kt` → `ArchivosScreen` |
| 9.3 | Consumo REST con Retrofit y corrutinas | `NetworkScreens.kt` → `RestScreen` |
| 10.2 | Red social con Room, cámara/galería y likes | `NetworkScreens.kt` → `SocialScreen` |
| 11.2 | Acelerómetro y detección de sacudida | `DeviceScreens.kt` → `SensoresScreen` |
| 12.1 | Permisos de ubicación, GPS y mapa con marcador | `DeviceScreens.kt` → `MapaScreen` |
| 13.2 | Notificaciones locales, canal, permiso y deep link | `DeviceScreens.kt` → `NotificacionesScreen` |
| 14.1 | WorkManager: ejecución, restricciones e historial | `AdvancedScreens.kt` → `WorkManagerScreen` |
| 14.2 | MVVM: Loading / Success / Error con StateFlow | `AdvancedScreens.kt` → `MvvmScreen` |
| 15.1 | Proyecto final integrador y demo | `AdvancedScreens.kt` → `FinalScreen` |

La pantalla de inicio (`HomeScreen.kt`) funciona como índice de las 15 prácticas.

---

## Capturas reales de la app

Todas las imágenes fueron tomadas de la app ejecutándose en un emulador Android, no son mockups.

### 2.2 · Entorno y Hello World
![Entorno](docs/capturas/2.2_entorno_top.png)

### 5.2 · Registro con persistencia
![Registro vacío](docs/capturas/5.2_registro_vacio.png)
![Registro lleno](docs/capturas/5.2_registro_lleno.png)
![Registro exitoso](docs/capturas/5.2_registro_exito.png)

### 7.1 · Room CRUD
![Lista Room](docs/capturas/7.1_room_lista.png)
![Formulario Room](docs/capturas/7.1_room_formulario.png)
![Producto agregado](docs/capturas/7.1_room_agregado.png)

### 7.2 · Gestor de tareas
![Lista de tareas](docs/capturas/7.2_tareas_lista.png)
![Nueva tarea](docs/capturas/7.2_tareas_nueva.png)
![Tarea completada](docs/capturas/7.2_tareas_completada.png)

### 8.2 · Galería con Coil
![Galería](docs/capturas/8.2_galeria.png)

### 8.3 · Cámara y permisos
![Permiso de cámara](docs/capturas/8.3_permiso.png)
![Foto capturada](docs/capturas/8.3_camara_captura.png)
![Foto guardada](docs/capturas/8.3_camara_guardada.png)

### 9.2 · Archivos internos y externos
![Archivos](docs/capturas/9.2_archivos.png)

### 9.3 · REST con Retrofit
![REST](docs/capturas/9.3_rest.png)

### 10.2 · Red social
![Social](docs/capturas/10.2_social.png)
![Publicación con imagen](docs/capturas/10.2_social_publicado.png)

### 11.2 · Sensores
![Sensores](docs/capturas/11.2_sensores.png)
![Sacudida detectada](docs/capturas/11.2_sensores_sacudida.png)

### 12.1 · GPS y mapas
![Mapa con marcador](docs/capturas/12.1_mapa3.png)

### 13.2 · Notificaciones y deep link
![Notificaciones](docs/capturas/13.2_notificaciones.png)
![Barra de notificaciones](docs/capturas/13.2_notificacion_shade.png)
![Deep link](docs/capturas/13.2_deeplink.png)

### 14.1 · WorkManager
![WorkManager inicial](docs/capturas/14.1_work_inicial.png)
![WorkManager ejecutado](docs/capturas/14.1_work_ejecutado.png)

### 14.2 · MVVM
![Loading](docs/capturas/14.2_mvvm_loading.png)
![Success](docs/capturas/14.2_mvvm_success.png)
![Error](docs/capturas/14.2_mvvm_error.png)

### 15.1 · Proyecto final
![Proyecto final](docs/capturas/15.1_final_top.png)

---

## Estructura del proyecto

```
PideYa/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/pideya/app/
│       │   ├── MainActivity.kt          # actividad única + deep link pideya://pedidos
│       │   ├── data/Data.kt             # Room, SharedPreferences, Retrofit, ViewModels, WorkManager, Notifier
│       │   └── ui/
│       │       ├── Common.kt            # componentes reutilizables
│       │       ├── navigation/          # NavHost y rutas
│       │       ├── screens/             # 15 pantallas de las actividades
│       │       └── theme/               # tema Material 3
│       └── res/                         # recursos, icono de notificación, temas
├── docs/
│   ├── ARQUITECTURA.md
│   └── capturas/                        # evidencia real de ejecución
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

---

## Requisitos para compilar

1. Abrir la carpeta del proyecto en Android Studio (AGP 9.4.1) o usar la terminal.
2. Tener instalado el SDK de Android 36 y JDK 25 (el JBR de Android Studio sirve).
3. Compilar:

```bash
export JAVA_HOME=/opt/android-studio/jbr
export ANDROID_HOME=$HOME/Android/Sdk
./gradlew :app:assembleDebug
```

4. Instalar en un emulador o dispositivo con Android 7.0+:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

> **Nota:** con AGP 9 y Kotlin integrado se requiere `android.disallowKotlinSourceSets=false` en `gradle.properties` para que KSP/Room procese correctamente las fuentes.

---

## Permisos utilizados

- `INTERNET` y `ACCESS_NETWORK_STATE`: Retrofit, Coil y osmdroid.
- `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`: GPS y mapa (se solicitan en tiempo de ejecución).
- `CAMERA`: captura con `TakePicturePreview` (se solicita en tiempo de ejecución).
- `POST_NOTIFICATIONS`: notificaciones locales en Android 13+.
- `WRITE_EXTERNAL_STORAGE` con `maxSdkVersion=28`: compatibilidad con versiones antiguas; en Android moderno se usa almacenamiento específico de la app.

---

## Decisiones y limitaciones documentadas

- **Mapas:** se usa **osmdroid + OpenStreetMap** porque el entorno no cuenta con una API key de Google Maps. La lógica de ubicación, permisos y marcador es la misma; para migrar a Google Maps solo se sustituye la vista del mapa y se agrega la clave.
- **Push:** la app implementa notificaciones locales reales, canal, permiso y **deep link** `pideya://pedidos`. El código de FCM queda preparado, pero no se incluye `google-services.json` ni credenciales de Firebase por seguridad. El botón “Simular push con deep link” demuestra el flujo completo.
- **Cámara del emulador:** se usó `-camera-back virtualscene -camera-front emulated`; la foto resultante es de baja resolución porque es la escena virtual del emulador.
- **Almacenamiento externo:** se usa `getExternalFilesDir()` para cumplir con scoped storage en Android 10+ sin solicitar permisos peligrosos innecesarios.

---

## Repositorio

https://github.com/Darinka-web/PideYa

## Autor

Angela Darinka Quiñonez Reyes — Ingeniería en Software, FIM UAS.
