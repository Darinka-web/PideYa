package com.pideya.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pideya.app.ui.StatChip
import com.pideya.app.ui.navigation.Routes

data class PracticeItem(
    val numero: String,
    val titulo: String,
    val descripcion: String,
    val ruta: String,
    val icon: ImageVector,
    val color: Color
)

data class PracticeGroup(val unidad: String, val items: List<PracticeItem>)

private val grupos = listOf(
    PracticeGroup(
        "2",
        listOf(
            PracticeItem("2.2", "Entorno y Hello World", "SDK, emulador y primera app en Compose", Routes.ENTORNO, Icons.Filled.PhoneAndroid, Color(0xFFEA580C))
        )
    ),
    PracticeGroup(
        "5",
        listOf(
            PracticeItem("5.2", "Mini Proyecto 01 · Registro", "Formulario, SharedPreferences y navegación", Routes.REGISTRO, Icons.Filled.Person, Color(0xFF0F766E))
        )
    ),
    PracticeGroup(
        "7",
        listOf(
            PracticeItem("7.1", "Práctica 08 · Room", "Catálogo local con operaciones CRUD", Routes.ROOM, Icons.Filled.Storefront, Color(0xFF7C3AED)),
            PracticeItem("7.2", "Mini Proyecto 02 · Tareas", "Gestor de tareas con Room y filtros", Routes.TAREAS, Icons.Filled.CheckCircle, Color(0xFF2563EB))
        )
    ),
    PracticeGroup(
        "8",
        listOf(
            PracticeItem("8.2", "Práctica 09 · Galería", "Imágenes remotas y caché con Coil", Routes.GALERIA, Icons.Filled.PhotoLibrary, Color(0xFFDB2777)),
            PracticeItem("8.3", "Práctica 10 · Cámara", "Captura y almacenamiento de fotografías", Routes.CAMARA, Icons.Filled.CameraAlt, Color(0xFF0891B2))
        )
    ),
    PracticeGroup(
        "9",
        listOf(
            PracticeItem("9.2", "Práctica 11 · Archivos", "Lectura y escritura interna y externa", Routes.ARCHIVOS, Icons.Filled.Folder, Color(0xFFCA8A04)),
            PracticeItem("9.3", "Práctica 12 · REST", "Consumo de API con Retrofit", Routes.REST, Icons.Filled.Cloud, Color(0xFF0284C7))
        )
    ),
    PracticeGroup(
        "10",
        listOf(
            PracticeItem("10.2", "Mini Proyecto 03 · Social", "Publicaciones, fotos y likes", Routes.SOCIAL, Icons.Filled.Send, Color(0xFF9333EA))
        )
    ),
    PracticeGroup(
        "11",
        listOf(
            PracticeItem("11.2", "Práctica 13 · Sensores", "Acelerómetro y detección de movimiento", Routes.SENSORES, Icons.Filled.Sensors, Color(0xFF16A34A))
        )
    ),
    PracticeGroup(
        "12",
        listOf(
            PracticeItem("12.1", "Práctica 14 · GPS y Mapas", "Ubicación y mapa con marcador", Routes.MAPA, Icons.Filled.Map, Color(0xFFDC2626))
        )
    ),
    PracticeGroup(
        "13",
        listOf(
            PracticeItem("13.2", "Práctica 15 · Notificaciones", "Canales, permisos y avisos de pedidos", Routes.NOTIFICACIONES, Icons.Filled.Notifications, Color(0xFFEA580C))
        )
    ),
    PracticeGroup(
        "14",
        listOf(
            PracticeItem("14.1", "Práctica 16 · WorkManager", "Trabajo en segundo plano con restricciones", Routes.WORK, Icons.Filled.Sync, Color(0xFF0F766E)),
            PracticeItem("14.2", "Práctica 17 · MVVM", "Estados Loading, Success y Error", Routes.MVVM, Icons.Filled.AccountTree, Color(0xFF7C3AED))
        )
    ),
    PracticeGroup(
        "15",
        listOf(
            PracticeItem("15.1", "Proyecto Final · PideYa", "Demo integradora y presentación", Routes.FINAL, Icons.Filled.RocketLaunch, Color(0xFFEA580C))
        )
    )
)

@Composable
fun HomeScreen(onNavigate: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        item { HomeHeader() }
        grupos.forEach { grupo ->
            item(key = "unidad-${grupo.unidad}") {
                Text(
                    text = "UNIDAD ${grupo.unidad}",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 20.dp, top = 18.dp, bottom = 6.dp)
                )
            }
            items(grupo.items, key = { it.ruta }) { item ->
                PracticeCard(item) { onNavigate(item.ruta) }
            }
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Proyecto integrador · Desarrollo Móvil Nativo",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "ANGELA DARINKA QUIÑONEZ REYES · 17000459",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun HomeHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFFF97316), Color(0xFFC2410C))
                )
            )
            .padding(horizontal = 20.dp, vertical = 22.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Storefront,
                        contentDescription = null,
                        tint = Color(0xFFEA580C),
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.size(12.dp))
                Column {
                    Text(
                        text = "PideYa",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Pedidos y citas locales",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Tu negocio, a un pedido de distancia",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatChip("15 prácticas", Color.White)
                StatChip("Kotlin + Compose", Color.White)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatChip("Room + REST", Color.White)
                StatChip("Material 3", Color.White)
            }
        }
    }
}

@Composable
private fun PracticeCard(item: PracticeItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(item.color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = item.color,
                    modifier = Modifier.size(25.dp)
                )
            }
            Spacer(modifier = Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.numero} · ${item.titulo}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Abrir",
                tint = MaterialTheme.colorScheme.outline
            )
        }
    }
}
