# PideYa

**Eslogan:** Tu negocio, a un pedido de distancia.

Aplicación móvil nativa para Android desarrollada en Kotlin + Jetpack Compose. Conecta a pequeños comercios locales con sus clientes para gestionar catálogo, pedidos, citas e inventario en tiempo real.

## Ficha técnica

| Elemento | Versión / valor |
|---|---|
| IDE | Android Studio 2026.1.4 (build AI-261.26222.65.2614.16204760) |
| Lenguaje | Kotlin 2.2.x |
| UI | Jetpack Compose (Material 3) |
| SDK de compilación | Android 37 (Android 16) |
| SDK mínimo | API 24 (Android 7.0) |
| SDK objetivo | API 37 |
| JDK | OpenJDK 25.0.3 (JBR incluido en Android Studio) |
| Gradle | 9.6.0 |
| Android Gradle Plugin | 9.4.1 |
| Arquitectura | MVVM + Repository + capa de datos local (Room) y remota (Retrofit) |
| Control de versiones | Git / GitHub |

## Estructura del proyecto

```
PideYa/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/com/pideya/app/
│           │   ├── MainActivity.kt
│           │   ├── data/            # modelos, Room, Retrofit, repositorios
│           │   ├── ui/
│           │   │   ├── theme/       # colores, tipografía, tema Material 3
│           │   │   ├── navigation/  # NavHost y rutas
│           │   │   └── screens/     # pantallas Compose
│           │   └── viewmodel/       # ViewModels y UiState
│           └── res/
│               ├── values/          # strings, themes
│               └── xml/             # FileProvider, backups
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── docs/
│   └── ARQUITECTURA.md
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── .gitignore
```

## Módulos funcionales previstos

1. **Autenticación**: registro e inicio de sesión de comerciantes y clientes.
2. **Comercios**: alta, edición y catálogo de productos/servicios.
3. **Pedidos y citas**: carrito, calendario y confirmación en tiempo real.
4. **Inventario**: control de existencias y alertas de stock.
5. **Notificaciones**: push para pedidos nuevos y citas confirmadas.
6. **Geolocalización**: comercios cercanos y tiempos de entrega.

## Requisitos para compilar

1. Abrir la carpeta del proyecto en Android Studio 2026.1.4 o superior.
2. Sincronizar Gradle (Gradle 9.6.0, AGP 9.4.1, JDK 25).
3. Ejecutar en un emulador con API 24+ o dispositivo físico.

## Repositorio

https://github.com/Darinka-web/PideYa

## Autor

Angela Darinka Quiñonez Reyes — Desarrollo Móvil Nativo, FIM UAS.
