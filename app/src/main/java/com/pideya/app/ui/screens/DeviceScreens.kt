package com.pideya.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.pideya.app.data.Notifier
import com.pideya.app.ui.CodeBlock
import com.pideya.app.ui.InfoRow
import com.pideya.app.ui.PracticeScaffold
import com.pideya.app.ui.ScreenColumn
import com.pideya.app.ui.SectionCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sqrt

@Composable
fun SensoresScreen(navController: NavController) {
    val context = LocalContext.current
    var valores by remember { mutableStateOf(floatArrayOf(0f, 0f, 0f)) }
    var sacudidas by remember { mutableStateOf(0) }
    var disponible by remember { mutableStateOf(true) }
    var ultimaSacudida by remember { mutableStateOf(0L) }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val acelerometro = sensorManager.getDefaultSensor(android.hardware.Sensor.TYPE_ACCELEROMETER)
        if (acelerometro == null) disponible = false
        val listener = object : android.hardware.SensorEventListener {
            override fun onSensorChanged(event: android.hardware.SensorEvent) {
                valores = floatArrayOf(event.values[0], event.values[1], event.values[2])
                val magnitud = sqrt(
                    (valores[0] * valores[0] + valores[1] * valores[1] + valores[2] * valores[2]).toDouble()
                ).toFloat()
                val ahora = System.currentTimeMillis()
                if (magnitud > 15f && ahora - ultimaSacudida > 800) {
                    sacudidas++
                    ultimaSacudida = ahora
                }
            }

            override fun onAccuracyChanged(sensor: android.hardware.Sensor?, accuracy: Int) = Unit
        }
        if (acelerometro != null) {
            sensorManager.registerListener(
                listener,
                acelerometro,
                android.hardware.SensorManager.SENSOR_DELAY_UI
            )
        }
        onDispose { sensorManager.unregisterListener(listener) }
    }

    val magnitud = sqrt(
        (valores[0] * valores[0] + valores[1] * valores[1] + valores[2] * valores[2]).toDouble()
    ).toFloat()

    PracticeScaffold(
        title = "Práctica 13 · Sensores",
        subtitle = "Actividad 11.2",
        navController = navController
    ) { padding ->
        ScreenColumn(padding) {
            if (!disponible) {
                SectionCard("Sensor no disponible", Icons.Filled.Refresh) {
                    Text("Este dispositivo no reporta acelerómetro.")
                }
            }

            SectionCard("Acelerómetro en vivo", Icons.Filled.Notifications) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    EjeCard("X", valores[0], Color(0xFFEA580C), Modifier.weight(1f))
                    EjeCard("Y", valores[1], Color(0xFF0F766E), Modifier.weight(1f))
                    EjeCard("Z", valores[2], Color(0xFF7C3AED), Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Magnitud: ${"%.2f".format(magnitud)} m/s²",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                LinearProgressIndicator(
                    progress = { (magnitud / 20f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                )
            }

            SectionCard("Detección de movimiento", Icons.Filled.CheckCircle) {
                Text(
                    text = "$sacudidas",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "sacudidas detectadas (magnitud mayor a 15 m/s²)",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedButton(
                    onClick = { sacudidas = 0 },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Reiniciar contador")
                }
            }

            SectionCard("Cómo probar en el emulador", Icons.Filled.Code) {
                Text(
                    text = "Los valores del acelerómetro se pueden simular desde la consola del emulador:",
                    style = MaterialTheme.typography.bodyMedium
                )
                CodeBlock(
                    "adb emu sensor set acceleration 0:9.8:0\n" +
                        "adb emu sensor set acceleration 9.8:0:0\n" +
                        "adb emu sensor set acceleration 0:0:9.8"
                )
            }
        }
    }
}

@Composable
private fun EjeCard(
    eje: String,
    valor: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = eje,
                style = MaterialTheme.typography.labelLarge,
                color = color,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "%.2f".format(valor),
                style = MaterialTheme.typography.titleMedium,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun MapaScreen(navController: NavController) {
    val context = LocalContext.current
    var latitud by remember { mutableFloatStateOf(25.7903f) }
    var longitud by remember { mutableFloatStateOf(-108.9859f) }
    var precision by remember { mutableFloatStateOf(0f) }
    var actualizado by remember { mutableStateOf("--:--:--") }
    var mapView by remember { mutableStateOf<MapView?>(null) }
    var permiso by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permisoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido -> permiso = concedido }

    LaunchedEffect(Unit) {
        if (!permiso) permisoLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    DisposableEffect(permiso) {
        if (!permiso) {
            onDispose { }
        } else {
            val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    latitud = location.latitude.toFloat()
                    longitud = location.longitude.toFloat()
                    precision = location.accuracy
                    actualizado = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                    mapView?.controller?.setCenter(GeoPoint(location.latitude, location.longitude))
                    mapView?.invalidate()
                }

                override fun onProviderEnabled(provider: String) = Unit
                override fun onProviderDisabled(provider: String) = Unit

                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) = Unit
            }
            try {
                manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)?.let { location ->
                    latitud = location.latitude.toFloat()
                    longitud = location.longitude.toFloat()
                    precision = location.accuracy
                    actualizado = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                }
                manager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    2_000L,
                    1f,
                    listener
                )
            } catch (e: SecurityException) {
                // Sin permiso no se pueden recibir actualizaciones.
            }
            onDispose { manager.removeUpdates(listener) }
        }
    }

    PracticeScaffold(
        title = "Práctica 14 · GPS y Mapas",
        subtitle = "Actividad 12.1",
        navController = navController
    ) { padding ->
        ScreenColumn(padding) {
            SectionCard("Ubicación actual", Icons.Filled.Notifications) {
                InfoRow("Latitud", "%.6f".format(latitud))
                InfoRow("Longitud", "%.6f".format(longitud))
                InfoRow("Precisión", "%.1f m".format(precision))
                InfoRow("Actualizado", actualizado)
                InfoRow("Permiso GPS", if (permiso) "Concedido" else "Pendiente")
                if (!permiso) {
                    Button(
                        onClick = { permisoLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Conceder permiso de ubicación")
                    }
                }
            }

            SectionCard("Mapa con marcador", Icons.Filled.Cloud) {
                AndroidView(
                    factory = { ctx ->
                        Configuration.getInstance().userAgentValue =
                            "PideYa/1.0 (proyecto escolar; angela.darinka2005@gmail.com)"
                        Configuration.getInstance().osmdroidBasePath = File(ctx.filesDir, "osmdroid")
                        Configuration.getInstance().osmdroidTileCache =
                            File(ctx.filesDir, "osmdroid/tiles")
                        MapView(ctx).apply {
                            setTileSource(TileSourceFactory.MAPNIK)
                            setMultiTouchControls(true)
                            controller.setZoom(15.5)
                            controller.setCenter(GeoPoint(latitud.toDouble(), longitud.toDouble()))
                            overlays.add(
                                Marker(this).apply {
                                    position = GeoPoint(latitud.toDouble(), longitud.toDouble())
                                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                    title = "UAS Los Mochis"
                                    snippet = "PideYa · punto de entrega"
                                }
                            )
                            onResume()
                            mapView = this
                        }
                    },
                    update = { mapa ->
                        mapa.controller.setCenter(GeoPoint(latitud.toDouble(), longitud.toDouble()))
                        mapa.overlays.filterIsInstance<Marker>().firstOrNull()?.position =
                            GeoPoint(latitud.toDouble(), longitud.toDouble())
                        mapa.invalidate()
                    },
                    onRelease = { mapa -> mapa.onPause() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
            }

            SectionCard("GPS del emulador", Icons.Filled.Code) {
                Text(
                    text = "Para mover la ubicación del emulador se usa una coordenada de Los Mochis, Sinaloa:",
                    style = MaterialTheme.typography.bodyMedium
                )
                CodeBlock("adb emu geo fix -108.9859 25.7903")
                Text(
                    text = "El mapa usa osmdroid + OpenStreetMap para poder demostrar la integración sin una API key de Google Maps. El código de ubicación es compatible con Google Maps si se agrega la clave.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun NotificacionesScreen(navController: NavController) {
    val context = LocalContext.current
    var permiso by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var enviadas by remember { mutableStateOf(0) }
    var programada by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val permisoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido -> permiso = concedido }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 && !permiso) {
            permisoLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    PracticeScaffold(
        title = "Práctica 15 · Notificaciones",
        subtitle = "Actividad 13.2",
        navController = navController
    ) { padding ->
        ScreenColumn(padding) {
            SectionCard("Canal de notificaciones", Icons.Filled.Notifications) {
                InfoRow("Canal", "pideya_pedidos")
                InfoRow("Importancia", "HIGH")
                InfoRow("Permiso", if (permiso) "Concedido" else "Pendiente")
                if (!permiso) {
                    Button(
                        onClick = { permisoLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Conceder permiso")
                    }
                }
            }

            Button(
                onClick = {
                    Notifier.enviar(
                        context,
                        "Pedido listo",
                        "Tu pedido #P-1042 está listo para recoger. ¡Gracias por comprar local!"
                    )
                    enviadas++
                },
                enabled = permiso,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Notifications, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text("Enviar notificación de pedido")
            }

            OutlinedButton(
                onClick = {
                    Notifier.enviar(
                        context,
                        "Nuevo pedido (push simulado)",
                        "Pedido #P-2048 de Café Central. Toca para abrir el panel de notificaciones de PideYa."
                    )
                    enviadas++
                },
                enabled = permiso,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Cloud, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text("Simular push con deep link")
            }

            OutlinedButton(
                onClick = {
                    programada = true
                    scope.launch {
                        delay(8_000)
                        Notifier.enviar(
                            context,
                            "Recordatorio PideYa",
                            "Han pasado 8 segundos. Este es un recordatorio programado."
                        )
                        enviadas++
                        programada = false
                    }
                },
                enabled = permiso && !programada,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Send, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text(if (programada) "Recordatorio programado..." else "Programar recordatorio (8 s)")
            }

            if (enviadas > 0) {
                SectionCard("Notificaciones enviadas ($enviadas)", Icons.Filled.CheckCircle) {
                    Text(
                        text = "Desliza la barra de estado hacia abajo para ver la notificación.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    CodeBlock("adb shell cmd statusbar expand-notifications")
                }
            }

            SectionCard("Firebase Cloud Messaging", Icons.Filled.Cloud) {
                Text(
                    text = "La app está preparada para notificaciones push. Para producción se agrega google-services.json y se registra el token de FCM.",
                    style = MaterialTheme.typography.bodyMedium
                )
                CodeBlock(
                    "FirebaseMessaging.getInstance().token\n" +
                        "  .addOnSuccessListener { token ->\n" +
                        "    registrarToken(token)\n" +
                        "  }"
                )
            }

            SectionCard("Deep link de la notificación", Icons.Filled.Code) {
                Text(
                    text = "El PendingIntent abre pideya://pedidos. El NavHost tiene registrado ese deep link y lleva directo a esta pantalla; también se puede probar desde adb.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                CodeBlock(
                    "adb shell am start -a android.intent.action.VIEW \\\n" +
                        "  -d \"pideya://pedidos\" com.pideya.app"
                )
            }

            SectionCard("NotificationCompat", Icons.Filled.Code) {
                CodeBlock(
                    "NotificationCompat.Builder(context, CANAL)\n" +
                        "  .setSmallIcon(R.drawable.ic_stat_pideya)\n" +
                        "  .setContentTitle(\"Pedido listo\")\n" +
                        "  .setContentText(\"Tu pedido está listo\")\n" +
                        "  .build()"
                )
            }
        }
    }
}
