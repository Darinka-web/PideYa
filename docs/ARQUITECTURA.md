# Arquitectura de PideYa

PideYa sigue el patrón **MVVM** con una separación en tres capas:

- **Presentación (UI)**: Jetpack Compose + ViewModels con `StateFlow`.
- **Dominio**: casos de uso y modelos de negocio (comercio, pedido, cita, producto).
- **Datos**: repositorios que combinan Room (persistencia local) y Retrofit (API REST).

## Flujo de datos

```
UI (Compose) -> ViewModel -> Repository -> { Room | Retrofit }
```

## Decisiones iniciales

1. Kotlin + Compose para una UI declarativa y reactiva.
2. Room para funcionamiento offline del catálogo e historial.
3. Retrofit + Kotlin Serialization para el consumo de la API REST.
4. Navegación con `Navigation Compose` y rutas tipadas.
5. Notificaciones con Firebase Cloud Messaging.
