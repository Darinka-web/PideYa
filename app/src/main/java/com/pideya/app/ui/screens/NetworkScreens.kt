package com.pideya.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.pideya.app.data.ApiClient
import com.pideya.app.data.PostDto
import com.pideya.app.data.Publicacion
import com.pideya.app.data.PublicacionesViewModel
import com.pideya.app.ui.CodeBlock
import com.pideya.app.ui.InfoRow
import com.pideya.app.ui.PracticeScaffold
import com.pideya.app.ui.ScreenColumn
import com.pideya.app.ui.SectionCard
import com.pideya.app.ui.SoftDivider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RestScreen(navController: NavController) {
    var publicaciones by remember { mutableStateOf<List<PostDto>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var recarga by remember { mutableStateOf(0) }

    LaunchedEffect(recarga) {
        cargando = true
        error = null
        try {
            publicaciones = ApiClient.api.posts()
        } catch (e: Exception) {
            error = e.message ?: "No se pudo conectar con el servicio"
        } finally {
            cargando = false
        }
    }

    PracticeScaffold(
        title = "Práctica 12 · REST",
        subtitle = "Actividad 9.3",
        navController = navController,
        actions = {
            IconButton(onClick = { recarga++ }) {
                Icon(Icons.Filled.Refresh, contentDescription = "Recargar")
            }
        }
    ) { padding ->
        ScreenColumn(padding) {
            SectionCard("Consumo de API REST", Icons.Filled.Cloud) {
                InfoRow("Endpoint", "jsonplaceholder.typicode.com/posts")
                InfoRow("Cliente", "Retrofit 2.11 + Gson")
                InfoRow("Método", "GET /posts")
            }

            when {
                cargando -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                error != null -> {
                    SectionCard("Error de conexión", Icons.Filled.Error) {
                        Text(
                            text = error!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(onClick = { recarga++ }) { Text("Reintentar") }
                    }
                }

                else -> {
                    SectionCard("Respuesta (${publicaciones.size} publicaciones)", Icons.Filled.List) {
                        publicaciones.take(6).forEachIndexed { index, post ->
                            Column {
                                Text(
                                    text = "• ${post.title}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = post.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (index != publicaciones.take(6).lastIndex) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 7.dp))
                            }
                        }
                    }
                }
            }

            SectionCard("Retrofit + corrutinas", Icons.Filled.Code) {
                CodeBlock(
                    "interface PideYaApi {\n" +
                        "  @GET(\"posts\") suspend fun posts(): List<PostDto>\n" +
                        "}\n\n" +
                        "val posts = ApiClient.api.posts()"
                )
            }
        }
    }
}

private val fotosSociales = listOf(
    "https://picsum.photos/seed/pideya-social-a/800/500",
    "https://picsum.photos/seed/pideya-social-b/800/500",
    "https://picsum.photos/seed/pideya-social-c/800/500",
    "https://picsum.photos/seed/pideya-social-d/800/500"
)

@Composable
fun SocialScreen(
    navController: NavController,
    vm: PublicacionesViewModel = viewModel()
) {
    val publicaciones by vm.publicaciones.collectAsState()
    val context = LocalContext.current
    var texto by remember { mutableStateOf("") }
    var imagen by remember { mutableStateOf<String?>(null) }
    var mostrarFotos by remember { mutableStateOf(false) }

    val camara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            imagen = guardarBitmap(context, bitmap)
        }
    }

    var permisoCamara by remember {
        mutableStateOf(
            androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permisoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        permisoCamara = concedido
        if (concedido) camara.launch(null)
    }

    LaunchedEffect(Unit) { vm.sembrar() }

    PracticeScaffold(
        title = "Mini Proyecto 03 · Social",
        subtitle = "Actividad 10.2",
        navController = navController
    ) { padding ->
        ScreenColumn(padding) {
            SectionCard("Nueva publicación", Icons.Filled.Send) {
                OutlinedTextField(
                    value = texto,
                    onValueChange = { texto = it },
                    label = { Text("¿Qué quieres compartir?") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                imagen?.let { ruta ->
                    AsyncImage(
                        model = if (ruta.startsWith("http")) ruta else File(ruta),
                        contentDescription = "Imagen adjunta",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            if (permisoCamara) camara.launch(null)
                            else permisoLauncher.launch(Manifest.permission.CAMERA)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = null)
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Cámara")
                    }
                    OutlinedButton(
                        onClick = { mostrarFotos = !mostrarFotos },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Imagen")
                    }
                }

                if (mostrarFotos) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        fotosSociales.forEach { url ->
                            AsyncImage(
                                model = url,
                                contentDescription = "Opción",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(78.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        imagen = url
                                        mostrarFotos = false
                                    }
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (texto.isNotBlank()) {
                            vm.publicar(texto.trim(), imagen)
                            texto = ""
                            imagen = null
                        }
                    },
                    enabled = texto.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Send, contentDescription = null)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Publicar")
                }
            }

            Text(
                text = "Publicaciones recientes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 4.dp, start = 2.dp)
            )

            publicaciones.forEach { publicacion ->
                PublicacionCard(
                    publicacion = publicacion,
                    onLike = { vm.darLike(publicacion) },
                    onDelete = { vm.borrar(publicacion) }
                )
            }

            SectionCard("Room + Coil + cámara", Icons.Filled.Code) {
                Text(
                    text = "Cada publicación se guarda en Room. La imagen puede venir de la cámara (archivo local) o de una URL remota, y Coil se encarga de mostrarla.",
                    style = MaterialTheme.typography.bodyMedium
                )
                CodeBlock(
                    "@Insert suspend fun insertarPublicacion(p: Publicacion)\n" +
                        "AsyncImage(model = imagen, contentDescription = null)"
                )
            }
        }
    }
}

@Composable
private fun PublicacionCard(
    publicacion: Publicacion,
    onLike: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = publicacion.autor.firstOrNull()?.toString() ?: "P",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.size(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = publicacion.autor,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = SimpleDateFormat("dd MMM · HH:mm", Locale.getDefault())
                            .format(Date(publicacion.fecha)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Eliminar",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = publicacion.texto,
                style = MaterialTheme.typography.bodyMedium
            )

            publicacion.imagen?.let { ruta ->
                Spacer(modifier = Modifier.height(10.dp))
                AsyncImage(
                    model = if (ruta.startsWith("http")) ruta else File(ruta),
                    contentDescription = "Imagen de la publicación",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            SoftDivider()
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onLike) {
                    Icon(
                        imageVector = if (publicacion.likes > 0) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Me gusta",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("${publicacion.likes} me gusta")
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Room",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
